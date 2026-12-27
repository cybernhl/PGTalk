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
package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.TalkMoneyActivityRecord;
import org.springblade.im.finance.enums.ActivityType;
import org.springblade.im.mapper.TalkMoneyActivityRecordMapper;
import org.springblade.activity.service.ITalkMoneyActivityRecordService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * TalkMoney活动记录 服务实现类
 *
 * @author BladeX
 * @since 2021-05-07
 */
@Service
public class TalkMoneyActivityRecordServiceImpl extends ServiceImpl<TalkMoneyActivityRecordMapper, TalkMoneyActivityRecord> implements ITalkMoneyActivityRecordService {

	@Override
	public Integer sumPartakeActivityCount(Long userId, Integer activityType, LocalDateTime startTime, LocalDateTime endTime) {
		return this.count(Wrappers.<TalkMoneyActivityRecord>lambdaQuery()
			.eq(TalkMoneyActivityRecord::getUserId, userId)
			.eq(TalkMoneyActivityRecord::getActivityType, activityType)
			.between(TalkMoneyActivityRecord::getCreateTime, startTime, endTime)
		);
	}

	@Override
	public boolean isExistReceiveAward(Long userId, Long associateUserId, Integer activityType) {
		return baseMapper.isExistReceiveAward(userId, associateUserId, activityType) > 0;
	}

	@Override
	public boolean isExistThatDayReceiveAward(Long userId, Long associateUserId, Integer activityType, LocalDateTime startTime, LocalDateTime endTime) {
		return baseMapper.isExistThatDayReceiveAward(userId, associateUserId, activityType, startTime, endTime) > 0;
	}

	@Override
	public BigDecimal sumActivityMoney(Long userId, LocalDateTime startTime, LocalDateTime endTime, boolean hasConsume) {
		Map<String, Object> result = this.getMap(Wrappers.<TalkMoneyActivityRecord>query()
			.select("IFNULL(sum(activity_award), 0) as total").lambda()
			.eq(TalkMoneyActivityRecord::getUserId, userId)
			.ne(!hasConsume, TalkMoneyActivityRecord::getActivityType, ActivityType.消费满额返利.getCode())
			.between(Func.isNotEmpty(startTime) && Func.isNotEmpty(endTime), TalkMoneyActivityRecord::getCreateTime, startTime, endTime));
		return new BigDecimal(result.get("total").toString());
	}
}
