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
package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateTimeUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.TalkMoneyActivity;
import org.springblade.im.activity.entity.TalkMoneyActivityRecord;
import org.springblade.im.activity.vo.TalkMoneyActivityVO;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.finance.enums.ActivityType;
import org.springblade.im.finance.enums.IncomeAndExpenses;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.mapper.TalkMoneyActivityMapper;
import org.springblade.im.service.ITalkMoneyActivityRecordService;
import org.springblade.im.service.ITalkMoneyActivityService;
import org.springblade.im.service.IWalletHistoryService;
import org.springblade.im.service.IWalletService;
import org.springblade.im.user.feign.ISendNoticeClient;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;

/**
 * TalkMoney活动 服务实现类
 *
 * @author BladeX
 * @since 2021-05-07
 */
@Service
public class TalkMoneyActivityServiceImpl extends ServiceImpl<TalkMoneyActivityMapper, TalkMoneyActivity> implements ITalkMoneyActivityService {

	@Autowired
	private IWalletHistoryService walletHistoryService;

	@Autowired
	private ITalkMoneyActivityRecordService talkMoneyActivityRecordService;

	@Autowired
	private IWalletService walletService;

	@Autowired
	private ISendNoticeClient sendNoticeClient;

	@Autowired
	private IFinanceClient financeClient;

	@Override
	public IPage<TalkMoneyActivityVO> selectTalkMoneyActivityPage(IPage<TalkMoneyActivityVO> page, TalkMoneyActivityVO talkMoneyActivity) {
		return page.setRecords(baseMapper.selectTalkMoneyActivityPage(page, talkMoneyActivity));
	}

	public TalkMoneyActivity getTalkMoneyActivity(Integer activityType) {
		return this.lambdaQuery().eq(TalkMoneyActivity::getActivityType, activityType).eq(TalkMoneyActivity::getStatus, YesNoEnum.是.getCode()).one();
	}

	@Override
	@GlobalTransactional
	public R processingConsumptionAward(String date) {
		int activityType = ActivityType.消费满额返利.getCode();
		Boolean isEnableTalkMoneyActivity = Func.toBoolean(ParamCache.getValue(SysConfigEnum.是否开启TalkMoney活动.getCode()), true);
		if (!isEnableTalkMoneyActivity) {
			return R.fail("活动未开启");
		}
		TalkMoneyActivity talkMoneyActivity = getTalkMoneyActivity(activityType);
		if (Func.isEmpty(talkMoneyActivity)) {
			return R.fail("活动未开启");
		}
		LocalDateTime now = LocalDateTime.now();
		LocalDateTime dateTime;
		if (Func.isBlank(date)) {
			dateTime = now.plusDays(-1);
		} else {
			dateTime = DateTimeUtil.parseDateTime(date);
		}
		// 月初
		LocalDateTime firstDay = DateUtils.getStartTime(dateTime.with(TemporalAdjusters.firstDayOfMonth()));
		// 月末
		LocalDateTime lastDay = LocalDateTime.of(dateTime.with(TemporalAdjusters.lastDayOfMonth()).toLocalDate(), LocalTime.MAX);

		Long startTime = firstDay.toInstant(ZoneOffset.of("+8")).toEpochMilli();
		Long endTime = lastDay.toInstant(ZoneOffset.of("+8")).toEpochMilli();
		BigDecimal limit = new BigDecimal(talkMoneyActivity.getActivityCondition().toString());
		List<Map<String, Object>> list = walletHistoryService.sumConsumptionMoney(startTime, endTime, limit,null);
		if (list.size() == 0) {
			return R.fail("未有满足条件的用户");
		}
		BigDecimal activityAward = talkMoneyActivity.getActivityAward();
		for (Map<String, Object> result : list) {
			long userId = Func.toLong(result.get("userId"));
			BigDecimal total = new BigDecimal(Func.toStr(result.get("total")));
			if (limit.compareTo(total) > 0) {
				continue;
			}
			R<Long> r = financeClient.singleTransaction(
				userId,
				userId,
				activityAward,
				"消費滿額返利",
				"",IncomeAndExpenses.收入.getCode(),
				WalletAccountEnum.PT账户.getCode(),
				MoneyTypeEnum.TalkMoney活动.getCode());
			boolean updateWallet = r.isSuccess();
			if (updateWallet) {
				TalkMoneyActivityRecord talkMoneyActivityRecord = new TalkMoneyActivityRecord();
				talkMoneyActivityRecord.setUserId(userId);
				talkMoneyActivityRecord.setCompletionConditions(total.stripTrailingZeros().toPlainString());
				talkMoneyActivityRecord.setActivityType(activityType);
				talkMoneyActivityRecord.setActivityAward(activityAward);
				talkMoneyActivityRecord.setStatus(1);
				talkMoneyActivityRecord.setCreateTime(now);
				talkMoneyActivityRecord.setUpdateTime(now);
				talkMoneyActivityRecord.setAssociateId(r.getData());
				talkMoneyActivityRecordService.save(talkMoneyActivityRecord);

				// 发送通知
				sendNoticeClient.sendTalkMoneyNotification(userId, activityType, activityAward);
			} else {
				throw new ServiceException("消費滿額返利交易失败");
			}
		}
		return R.success("成功发放奖励");
	}
}
