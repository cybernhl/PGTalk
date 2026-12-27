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
package org.springblade.user.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.cache.msg.SystemNoticeCacheManager;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.enums.SystemNoticeType;
import org.springblade.im.mapper.SystemNoticeMuteMapper;
import org.springblade.im.user.entity.SystemNoticeMute;
import org.springblade.im.user.vo.SystemNoticeStatusVO;
import org.springblade.user.service.ISystemNoticeMuteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 系統通知提醒 服务实现类
 *
 * @author BladeX
 * @since 2022-01-14
 */
@Service
public class SystemNoticeMuteServiceImpl extends ServiceImpl<SystemNoticeMuteMapper, SystemNoticeMute> implements ISystemNoticeMuteService {

	@Autowired
	private SystemNoticeCacheManager systemNoticeCacheManager;

	@Override
	public List<SystemNoticeStatusVO> getUserSystemNoticeStatus(Long userId) {
		List<SystemNoticeMute> list = this.lambdaQuery().eq(SystemNoticeMute::getUserId, userId).list();
		Map<Integer, List<SystemNoticeStatusVO>> noticeMap = list.stream().map(item -> {
			SystemNoticeStatusVO statusVO = new SystemNoticeStatusVO();
			statusVO.setNoticeType(item.getNoticeType());
			statusVO.setReceiveTip(item.getReceiveTip());
			return statusVO;
		}).collect(Collectors.groupingBy(SystemNoticeStatusVO::getNoticeType));
		List<SystemNoticeStatusVO> statusVOS = new ArrayList<>();
		SystemNoticeType[] values = SystemNoticeType.values();
		for (SystemNoticeType value : values) {
			List<SystemNoticeStatusVO> voList = noticeMap.get(value.getType());
			if (Func.isEmpty(voList)) {
				SystemNoticeStatusVO statusVO = new SystemNoticeStatusVO();
				statusVO.setNoticeType(value.getType());
				statusVO.setReceiveTip(1);
				statusVOS.add(statusVO);
			} else {
				statusVOS.add(voList.get(0));
			}
		}
		return statusVOS;
	}

	@Override
	@RedisLock(value = "updateSystemNoticeStatusLock:", param = "#userId")
	public Result updateSystemNoticeStatus(Long userId, int noticeType, int receiveTip) {
		SystemNoticeMute systemNoticeMute = this.lambdaQuery().eq(SystemNoticeMute::getUserId, userId).eq(SystemNoticeMute::getNoticeType, noticeType).one();
		if (Func.isEmpty(systemNoticeMute)) {
			systemNoticeMute = new SystemNoticeMute();
			systemNoticeMute.setUserId(userId);
			systemNoticeMute.setNoticeType(noticeType);
		}
		systemNoticeMute.setReceiveTip(receiveTip);
		boolean flag = this.saveOrUpdate(systemNoticeMute);
		if (flag) {
			systemNoticeCacheManager.updateSystemNoticeReceiveStatus(userId, noticeType, receiveTip == 0);
		}
		return Result.status(flag);
	}
}
