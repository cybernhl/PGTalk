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
package org.springblade.finance.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.enums.IsEnable;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.service.IDiamondActivityService;
import org.springblade.finance.service.IDiamondPurchaseRecordService;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.finance.entity.DiamondActivity;
import org.springblade.im.mapper.DiamondActivityMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 鑽石活动 服务实现类
 *
 * @author BladeX
 * @since 2022-10-21
 */
@Slf4j
@Service
public class DiamondActivityServiceImpl extends ServiceImpl<DiamondActivityMapper, DiamondActivity> implements IDiamondActivityService {

	@Autowired
	private IDiamondPurchaseRecordService diamondPurchaseRecordService;

	@Override
	public DiamondActivity enabledDiamondActivity() {
		Date now = DateUtils.now();
		return this.lambdaQuery().le(DiamondActivity::getStartTime, now).ge(DiamondActivity::getEndTime, now).eq(DiamondActivity::getStatus, IsEnable.enabled.getCode()).orderByDesc(DiamondActivity::getCreateTime).last("Limit 1").one();
	}

	@Override
	public boolean checkGiveQualifications(Long userId, Long activityId, BigDecimal payMoney) {
		DiamondActivity diamondActivity = this.getById(activityId);
		if (Func.isEmpty(diamondActivity) || !IsEnable.isEnable(diamondActivity.getStatus())) {
			return true;
		}
		BigDecimal rechargeGiveLimit = new BigDecimal(diamondActivity.getRechargeGiveLimit().toString());
		BigDecimal rechargeMoney = diamondPurchaseRecordService.countCurrentRechargeMoney(userId, diamondActivity.getId(), diamondActivity.getStartTime(), diamondActivity.getEndTime());
		log.info("鑽石活動：{}, 限制儲值金額：{}, 已儲值金額:{}, 儲值金額：{}", diamondActivity.getTitle(), rechargeGiveLimit, rechargeMoney, payMoney);
		if (rechargeMoney.compareTo(rechargeGiveLimit) > 0) {
			return false;
		}
		int result = rechargeMoney.add(payMoney).compareTo(rechargeGiveLimit);
		if (rechargeMoney.compareTo(BigDecimal.ZERO) == 0 && result >= 0) {
			return true;
		}
		return result <= 0;
	}

	@Override
	public boolean checkActivityTime(Long activityId) {
		DiamondActivity diamondActivity = this.getById(activityId);
		if (Func.isEmpty(diamondActivity) || !IsEnable.isEnable(diamondActivity.getStatus())) {
			return false;
		}
		LocalDateTime now = LocalDateTime.now();
		return diamondActivity.getStartTime().isBefore(now) && diamondActivity.getEndTime().isAfter(now);
	}
}
