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

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.activity.service.IConcertRefundRuleService;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.im.activity.entity.ConcertRefundRule;
import org.springblade.im.mapper.ConcertRefundRuleMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * 演唱會退票規則 服务实现类
 *
 * @author BladeX
 * @since 2022-03-23
 */
@Service
public class ConcertRefundRuleServiceImpl extends ServiceImpl<ConcertRefundRuleMapper, ConcertRefundRule> implements IConcertRefundRuleService {

	@Cacheable(cacheNames = "ConcertRefundRuleCache#86400", key = "#activityId")
	public List<ConcertRefundRule> getConcertRefundRuleList(Long activityId) {
		return this.lambdaQuery().eq(ConcertRefundRule::getActivityId, activityId).eq(ConcertRefundRule::getIsDeleted, YesNoEnum.否.getCode()).list();
	}

	/**
	 * 校驗是否能退票
	 *
	 * @author Tyd
	 * @date 2022-03-23 16:18
	 */
	@Override
	public boolean checkIfRefundTicket(Long activityId, LocalDate activityDate) {
		LocalDate now = LocalDate.now();
		List<ConcertRefundRule> concertRefundRuleList = getConcertRefundRuleList(activityId);
		// 演出日前第11日至30日內 左邊為 BeginDay 右邊為 EndDay
		if (concertRefundRuleList.size() > 0) {
			for (ConcertRefundRule concertRefundRule : concertRefundRuleList) {
				LocalDate beginDate = activityDate.minusDays(concertRefundRule.getEndDay());
				LocalDate endDate = activityDate.minusDays(concertRefundRule.getBeginDay());
				if (YesNoEnum.是.getCode().equals(concertRefundRule.getIfRefund()) && (beginDate.isBefore(now) && endDate.isAfter(now) || (beginDate.isEqual(now) || endDate.isEqual(now)))) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * 獲取當前匹配退票規則
	 *
	 * @author Tyd
	 * @date 2022-03-23 16:18
	 */
	@Override
	public ConcertRefundRule getRefundTicketRule(Long activityId, LocalDate activityDate) {
		LocalDate now = LocalDate.now();
		List<ConcertRefundRule> concertRefundRuleList = getConcertRefundRuleList(activityId);
		if (concertRefundRuleList.size() > 0) {
			for (ConcertRefundRule concertRefundRule : concertRefundRuleList) {
				LocalDate beginDate = activityDate.minusDays(concertRefundRule.getEndDay());
				LocalDate endDate = activityDate.minusDays(concertRefundRule.getBeginDay());
				if (YesNoEnum.是.getCode().equals(concertRefundRule.getIfRefund()) && (beginDate.isBefore(now) && endDate.isAfter(now) || (beginDate.isEqual(now) || endDate.isEqual(now)))) {
					return concertRefundRule;
				}
			}
		}
		return null;
	}
}
