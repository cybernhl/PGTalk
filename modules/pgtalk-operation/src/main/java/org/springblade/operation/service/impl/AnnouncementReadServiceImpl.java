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
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.mapper.AnnouncementReadMapper;
import org.springblade.im.operation.entity.Announcement;
import org.springblade.im.operation.entity.AnnouncementRead;
import org.springblade.operation.service.AnnouncementService;
import org.springblade.operation.service.IAnnouncementReadService;
import org.springblade.operation.service.NoticeUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 公告已读记录 服务实现类
 *
 * @author BladeX
 * @since 2021-10-20
 */
@Service
public class AnnouncementReadServiceImpl extends ServiceImpl<AnnouncementReadMapper, AnnouncementRead> implements IAnnouncementReadService {

	@Autowired
	private AnnouncementService announcementService;

	@Autowired
	private NoticeUserService noticeUserService;

	@Override
	public AnnouncementRead getAnnouncementReadRecord(Long userId) {
		return this.lambdaQuery().eq(AnnouncementRead::getUserId, userId).one();
	}

	@Override
	@RedisLock(value = "AnnouncementReadLock:", param = "#userId")
	public Result markRead(Long userId, Integer type) {
		Announcement announcement = announcementService.lambdaQuery()
			.select(Announcement::getId, Announcement::getSendTime)
			.eq(Announcement::getPublishFlag, 1)
			.eq(Announcement::getIsOfficial, 0)
			.eq(Announcement::getStatus, 1).orderByDesc(Announcement::getSendTime).last("Limit 1").one();
		if (Func.isEmpty(announcement)) {
			return Result.status(true);
		}
		AnnouncementRead announcementReadRecord = getAnnouncementReadRecord(userId);
		if (Func.isEmpty(announcementReadRecord)) {
			announcementReadRecord = new AnnouncementRead();
			announcementReadRecord.setUserId(userId);
		} else {
			if (announcementReadRecord.getAnnouncementId().equals(announcement.getId())) {
				return Result.createSimpleSuccess(TipConstant.SUCCESS);
			}
		}
		announcementReadRecord.setPublishTime(DateUtils.fromDate(announcement.getSendTime()));
		announcementReadRecord.setAnnouncementId(announcement.getId());
		boolean update = this.saveOrUpdate(announcementReadRecord);
		if (update) {
			noticeUserService.removeReadRecord(userId);
		}
		return Result.createSimpleSuccess(TipConstant.SUCCESS);
	}
}
