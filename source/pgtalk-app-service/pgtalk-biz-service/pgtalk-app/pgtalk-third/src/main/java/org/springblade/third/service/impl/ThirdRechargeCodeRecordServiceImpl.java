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
package org.springblade.third.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.mapper.ThirdRechargeCodeRecordMapper;
import org.springblade.im.third.entity.ThirdRechargeCodeRecord;
import org.springblade.im.third.enums.RechargeState;
import org.springblade.im.third.enums.TradeState;
import org.springblade.third.service.IThirdRechargeCodeRecordService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

/**
 * 儲值碼儲值記錄 服务实现类
 *
 * @author BladeX
 * @since 2022-10-20
 */
@Service
public class ThirdRechargeCodeRecordServiceImpl extends ServiceImpl<ThirdRechargeCodeRecordMapper, ThirdRechargeCodeRecord> implements IThirdRechargeCodeRecordService {

	@Override
	public ThirdRechargeCodeRecord getThirdRechargeCodeRecord(String outTradeNo, String mchId) {
		return this.lambdaQuery().eq(ThirdRechargeCodeRecord::getOutTradeNo, outTradeNo).eq(ThirdRechargeCodeRecord::getMchId, mchId).last("Limit 1").one();
	}

	@Override
	public boolean existRechargeOrderByRechargeCode(String rechargeCode, String mchId) {
		return this.lambdaQuery().eq(ThirdRechargeCodeRecord::getRechargeCode, rechargeCode).eq(ThirdRechargeCodeRecord::getMchId, mchId).last("Limit 1").count() > 0;
	}


	@Override
	public BigDecimal sumRechargePgTotalLimit(Long userId, Long startTime, Long endTime) {
		Map<String, Object> map = this.getMap(Wrappers.<ThirdRechargeCodeRecord>query().select("IFNULL(sum(amount),0) AS total ")
			.lambda().eq(ThirdRechargeCodeRecord::getUserId, userId)
			.in(ThirdRechargeCodeRecord::getTradeState, RechargeState.SUCCESS.name(), RechargeState.PENDING.name())
			.between(ThirdRechargeCodeRecord::getCreateTime, new Date(startTime), new Date(endTime)));
		String total = map.getOrDefault("total", "0").toString();
		return new BigDecimal(total);
	}

	@Override
	public BigDecimal sumRechargePgTotal(Long userId, String orderNo, Long startTime, Long endTime) {
		Map<String, Object> map = this.getMap(Wrappers.<ThirdRechargeCodeRecord>query().select("IFNULL(sum(amount),0) AS total ")
			.lambda().eq(ThirdRechargeCodeRecord::getUserId, userId)
				.ne(ThirdRechargeCodeRecord::getId, orderNo)
				.eq(ThirdRechargeCodeRecord::getTradeState, TradeState.SUCCESS.name())
			.between(ThirdRechargeCodeRecord::getCreateTime, new Date(startTime), new Date(endTime)));
		String total = map.getOrDefault("total", "0").toString();
		return new BigDecimal(total);
	}
}
