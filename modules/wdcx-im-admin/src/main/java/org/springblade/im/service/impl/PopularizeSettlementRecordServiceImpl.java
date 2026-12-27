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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import io.seata.spring.annotation.GlobalTransactional;
import org.springblade.common.enums.IsEnable;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateTimeUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.PopularizeSettlementRecordDTO;
import org.springblade.im.activity.entity.PopularizeActivity;
import org.springblade.im.activity.entity.PopularizeRecords;
import org.springblade.im.activity.entity.PopularizeSettlementRecord;
import org.springblade.im.activity.entity.PopularizeUser;
import org.springblade.im.activity.enums.PopularizeSettlementStatus;
import org.springblade.im.activity.vo.PopularizeSettlementRecordVO;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.enums.DestTypeEnum;
import org.springblade.im.finance.enums.IncomeAndExpenses;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.mapper.PopularizeSettlementRecordMapper;
import org.springblade.im.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 推广结算记录 服务实现类
 *
 * @author BladeX
 * @since 2021-06-02
 */
@Service
public class PopularizeSettlementRecordServiceImpl extends ServiceImpl<PopularizeSettlementRecordMapper, PopularizeSettlementRecord> implements IPopularizeSettlementRecordService {

	@Autowired
	private IPopularizeActivityService popularizeActivityService;

	@Autowired
	private IPopularizeUserService popularizeUserService;

	@Autowired
	private IPopularizeRecordsService popularizeRecordsService;

	@Autowired
	private IWalletHistoryService walletHistoryService;

	@Autowired
	private IWalletService walletService;

	@Autowired
	private IFinanceClient financeClient;

	private List<PopularizeSettlementRecord> getSettlementRecord() {
		return this.lambdaQuery().eq(PopularizeSettlementRecord::getStatus, PopularizeSettlementStatus.结算中.getCode()).list();
	}

	@Override
	public IPage<PopularizeSettlementRecordVO> selectPopularizeSettlementRecordPage(IPage<PopularizeSettlementRecordVO> page, PopularizeSettlementRecordDTO popularizeSettlementRecord) {
		QueryWrapper<PopularizeSettlementRecord> queryWrapper = new QueryWrapper<>();
		queryWrapper.eq(Func.isNotEmpty(popularizeSettlementRecord.getUserId()), "user_id", popularizeSettlementRecord.getUserId());
		queryWrapper.eq(Func.isNotEmpty(popularizeSettlementRecord.getStatus()), "psr.status", popularizeSettlementRecord.getStatus());
		queryWrapper.eq(Func.isNotEmpty(popularizeSettlementRecord.getId()), "psr.id", popularizeSettlementRecord.getId());
		queryWrapper.between(Func.isNotBlank(popularizeSettlementRecord.getStartTime()) && Func.isNotBlank(popularizeSettlementRecord.getEndTime()), "psr.create_time", popularizeSettlementRecord.getStartTime(), popularizeSettlementRecord.getEndTime());
		queryWrapper.like(Func.isNotBlank(popularizeSettlementRecord.getNickName()), "u.nickName", popularizeSettlementRecord.getNickName());
		queryWrapper.orderByDesc("psr.create_time");
		return page.setRecords(baseMapper.selectPopularizeSettlementRecordPage(page, queryWrapper));
	}

	/**
	 * 初始化需要结算用户
	 * @return
	 */
	private Map<Long, List<Long>> getPopularizeUserMap(LocalDateTime dateTime) {
		List<PopularizeUser> userList = popularizeUserService.getHasRecommendUserPopularizeUserList();
		Map<Long, Integer> userMap = userList.stream().collect(Collectors.toMap(PopularizeUser::getUserId, PopularizeUser::getPopularizeCount));
		Map<Long, List<Long>> popularizeUser = Maps.newHashMap();
		List<PopularizeRecords> popularizeRecordsList = popularizeRecordsService.getPopularizeRecordByEndTime(dateTime);
		for (PopularizeRecords popularizeRecords : popularizeRecordsList) {
			if (Func.isEmpty(userMap.get(popularizeRecords.getPopularizeUserId()))) {
				continue;
			}
			List<Long> userIdList = popularizeUser.get(popularizeRecords.getPopularizeUserId());
			if (Func.isEmpty(userIdList)) {
				List<Long> list = Lists.newArrayList();
				list.add(popularizeRecords.getUserId());
				popularizeUser.put(popularizeRecords.getPopularizeUserId(), list);
			} else {
				userIdList.add(popularizeRecords.getUserId());
				popularizeUser.put(popularizeRecords.getPopularizeUserId(), userIdList);
			}
		}
		return popularizeUser;
	}

	/**
	 * 结算记录
	 *
	 * @param userId
	 * @param reward
	 * @param consumerMoney
	 * @return
	 */
	private PopularizeSettlementRecord buildSettlementRecord(Long userId, BigDecimal forecastReward, BigDecimal reward, Integer popularizeCount, BigDecimal consumerMoney, LocalDateTime dateTime) {
		LocalDateTime now = LocalDateTime.now();
		String desc = dateTime.getMonthValue() + "月份鐵粉計劃收益";
		PopularizeSettlementRecord popularizeSettlementRecord = new PopularizeSettlementRecord();
		popularizeSettlementRecord.setId(IdWorker.getTimeId());
		popularizeSettlementRecord.setUserId(userId);
		popularizeSettlementRecord.setForecastReward(forecastReward);
		popularizeSettlementRecord.setReward(reward);
		popularizeSettlementRecord.setPopularizeCount(popularizeCount);
		popularizeSettlementRecord.setConsumerMoney(consumerMoney);
		popularizeSettlementRecord.setSettlementDesc(desc);
		popularizeSettlementRecord.setStatus(PopularizeSettlementStatus.待审核.getCode());
		popularizeSettlementRecord.setCreateTime(now);
		popularizeSettlementRecord.setUpdateTime(now);
		return popularizeSettlementRecord;
	}

	private BigDecimal calculateReward(PopularizeActivity popularizeActivity, BigDecimal rewardMoney, BigDecimal consumerMoney) {
		// 满额比例
		BigDecimal fullCondition = Func.isEmpty(popularizeActivity.getFullCondition()) ? BigDecimal.ZERO : MoneyFormatUtils.div(new BigDecimal(popularizeActivity.getFullCondition().toString()), new BigDecimal("100"), MoneyFormatUtils.DEF_DIV_SCALE);
		if (BigDecimal.ZERO.compareTo(fullCondition) == 0) {
			return BigDecimal.ZERO;
		}
		// 满额金额
		BigDecimal fullMoney = MoneyFormatUtils.mul(rewardMoney, fullCondition, MoneyFormatUtils.DEF_DIV_SCALE);
		if (consumerMoney.compareTo(fullMoney) >= 0) {
			return rewardMoney;
		} else {
			return MoneyFormatUtils.div(MoneyFormatUtils.mul(rewardMoney, consumerMoney, MoneyFormatUtils.CURRENCY_PRECISION), fullMoney, 0);
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = "SettlementPopularizeRewardLock", leaseTime = 60 * 60)
	public R settlementPopularizeReward(String date) {
		LocalDateTime dateTime;
		if (Func.isBlank(date)) {
			LocalDateTime now = LocalDateTime.now();
			dateTime = now.plusDays(-1);
		} else {
			dateTime = DateTimeUtil.parseDateTime(date).plusDays(-1);
		}
		PopularizeActivity popularizeActivity = popularizeActivityService.getOne(Wrappers.<PopularizeActivity>lambdaQuery().eq(PopularizeActivity::getStatus, IsEnable.enabled.getCode()));
		if (Func.isEmpty(popularizeActivity)) {
			return R.fail("活動尚未啟用");
		}
		Long startTime = DateUtils.getStartTime(dateTime.with(TemporalAdjusters.firstDayOfMonth())).toInstant(ZoneOffset.of("+8")).toEpochMilli();
		Long endTime = DateUtils.getEndTime(dateTime.with(TemporalAdjusters.lastDayOfMonth())).toInstant(ZoneOffset.of("+8")).toEpochMilli();
		Map<Long, List<Long>> popularizeUserMap = getPopularizeUserMap(dateTime);
		List<PopularizeSettlementRecord> list = Lists.newArrayList();
		for (Map.Entry<Long, List<Long>> entry : popularizeUserMap.entrySet()) {
			Long popularizeUserId = entry.getKey();
			List<Long> userIds = entry.getValue();
			// 消费金额
			BigDecimal consumptionMoney = walletHistoryService.sumConsumptionMoney(userIds, startTime, endTime);
			if (BigDecimal.ZERO.compareTo(consumptionMoney) >= 0) {
				continue;
			}
			// 推荐人数
			int popularizeCount = userIds.size();
			// 预计奖励金额
			BigDecimal forecastReward = MoneyFormatUtils.mul(popularizeActivity.getReward(), new BigDecimal(Func.toStr(popularizeCount)), 0);
			// 奖励金额
			BigDecimal reward = calculateReward(popularizeActivity, forecastReward, consumptionMoney);
 			if (BigDecimal.ZERO.compareTo(consumptionMoney) >= 0) {
				continue;
			}
			list.add(buildSettlementRecord(popularizeUserId, forecastReward, reward, popularizeCount, consumptionMoney, dateTime));
			if (list.size() >= 1000) {
				this.saveBatch(list);
				list.clear();
			}
		}
		if (list.size() > 0) {
			this.saveBatch(list);
		}
		return R.status(true);
	}

	@Override
	@GlobalTransactional
	public R giveOutRewards() {
		LocalDateTime now = LocalDateTime.now();
		List<PopularizeSettlementRecord> record = getSettlementRecord();
		for (PopularizeSettlementRecord popularizeSettlementRecord : record) {
			Long userId = popularizeSettlementRecord.getUserId();
			BigDecimal reward = popularizeSettlementRecord.getReward();
			R<Long> r = financeClient.singleTransaction(
				userId,
				userId,
				reward,
				popularizeSettlementRecord.getSettlementDesc(),
				"",
				IncomeAndExpenses.收入.getCode(),
				WalletAccountEnum.普通账户.getCode(),
				MoneyTypeEnum.铁粉计划活动.getCode()
				);
			if (!r.isSuccess()) {
				throw new ServiceException(userId + ": 铁粉计划活动交易失败");
			}
			Long history = r.getData();
			popularizeSettlementRecord.setStatus(PopularizeSettlementStatus.已结算.getCode());
			popularizeSettlementRecord.setCompleteTime(now);
			popularizeSettlementRecord.setAssociateId(history);
			this.updateById(popularizeSettlementRecord);
			popularizeUserService.updatePopularizeMoney(userId, reward);
		}
		return R.status(true);
	}
}
