/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.operation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.announcement.AnnouncementCacheManager;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.enums.AnnouncementType;
import org.springblade.im.mapper.AnnouncementMuteMapper;
import org.springblade.im.operation.entity.AnnouncementMessage;
import org.springblade.im.operation.entity.AnnouncementMute;
import org.springblade.operation.service.AnnouncementMessageService;
import org.springblade.operation.service.IAnnouncementMuteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 公告勿擾 服务实现类
 *
 * @author BladeX
 * @since 2021-12-01
 */
@Slf4j
@Service
public class AnnouncementMuteServiceImpl extends ServiceImpl<AnnouncementMuteMapper, AnnouncementMute> implements IAnnouncementMuteService {

	@Autowired
	private AnnouncementCacheManager announcementCacheManager;

	@Autowired
	private AnnouncementMessageService announcementMessageService;

	@Override
	public Result getAnnouncementNoticeStatus(Long userId, int announcementType) {
		return Result.data(this.lambdaQuery()
			.eq(AnnouncementMute::getUserId, userId)
			.eq(AnnouncementMute::getAnnouncementType, announcementType)
			.oneOpt().map(AnnouncementMute::getMute).orElse(0));
	}

	@Override
	@RedisLock(value = "updateAnnouncementNoticeStatusLock:", param = "#userId")
	public Result updateAnnouncementNoticeStatus(Long userId, int announcementType, int mute) {
		AnnouncementMute announcementMute = this.lambdaQuery().eq(AnnouncementMute::getUserId, userId).eq(AnnouncementMute::getAnnouncementType, announcementType).one();
		if (Func.isEmpty(announcementMute)) {
			announcementMute = new AnnouncementMute();
			announcementMute.setUserId(userId);
			announcementMute.setAnnouncementType(announcementType);
			announcementMute.setMute(mute);
		}
		announcementMute.setMute(mute);
		boolean update = this.saveOrUpdate(announcementMute);
		if (update) {
			if (mute == 2) {
				// 關閉訂閱 清除緩存
				if (AnnouncementType.isOfficial(announcementType)) {
					announcementCacheManager.delLastMsg(userId);
				} else {
					announcementCacheManager.delLastAnnouncementMsg(userId, announcementType);
				}
				// 更新訂閱狀態
				announcementCacheManager.updateAnnouncementSubscriptionStatus(userId, announcementType, true);
			} else {
				// 獲取最後一條公告 更新緩存
				AnnouncementMessage lastAnnouncement = announcementMessageService.getLastAnnouncement(announcementType);
				if (AnnouncementType.isOfficial(announcementType)) {
					announcementCacheManager.addLastMsg(userId, lastAnnouncement.getMsgId());
				} else {
					announcementCacheManager.addLastAnnouncementMsg(userId, announcementType, lastAnnouncement.getMsgId());
				}
				// 更新訂閱狀態
				announcementCacheManager.updateAnnouncementSubscriptionStatus(userId, announcementType, false);
			}
			return Result.createSimpleSuccess(TipConstant.SETTING_SUCCESS);
		}
		return Result.createSimpleSuccess(TipConstant.SETTING_ERROR);
	}
}
