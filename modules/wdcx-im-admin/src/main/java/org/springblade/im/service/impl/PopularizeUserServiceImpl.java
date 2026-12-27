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
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang.StringUtils;
import org.springblade.common.enums.IsEnable;
import org.springblade.im.activity.dto.PopularizeUserDTO;
import org.springblade.im.activity.entity.PopularizeActivity;
import org.springblade.im.activity.entity.PopularizeRecords;
import org.springblade.im.activity.entity.PopularizeUser;
import org.springblade.im.activity.vo.PopularizeUserVO;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.mapper.PopularizeUserMapper;
import org.springblade.im.service.*;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

/**
 * 服务实现类
 *
 * @author BladeX
 * @since 2021-06-02
 */
@Service
public class PopularizeUserServiceImpl extends ServiceImpl<PopularizeUserMapper, PopularizeUser> implements IPopularizeUserService {

	@Autowired
	private IPopularizeActivityService popularizeActivityService;
	@Autowired
	private IPopularizeRecordsService popularizeRecordsService;
	@Autowired
	private IWalletHistoryService walletHistoryService;
	@Autowired
	private IUserService userService;

	@Override
	public IPage<PopularizeUserVO> selectPopularizeUserPage(IPage<PopularizeUserVO> page, PopularizeUserDTO popularizeUser) {

		// 1. 活動
		PopularizeActivity popularizeActivity = popularizeActivityService.getPopularizeActivity();
		// 獎勵額度
		BigDecimal rewardAmount = popularizeActivity == null ? BigDecimal.ZERO : popularizeActivity.getReward();
		// 滿額獎金條件
		Integer fullCondition = popularizeActivity == null ? 0 : popularizeActivity.getFullCondition();
		// 2.分頁
		List<PopularizeUserVO> list = baseMapper.selectPopularizeUserPage(page, getQueryWrapper(popularizeUser));

		// 3.下線消費
		List<Long> popularizeUserIds = new ArrayList<>();
		for (PopularizeUserVO vo : list) {
			if (vo.getPopularizeCount() > 0) {
				popularizeUserIds.add(vo.getUserId());
			}
		}
		List<Long> totalUserIdList = new ArrayList<>();
		Map<Long, List<Long>> popularizeUserMap = new HashMap<>();
		if (popularizeUserIds.size() > 0) {
			popularizeUserMap = popularizeRecordsService.getPopularizeUser(popularizeUserIds);
		}
		Collection<List<Long>> listCollection = popularizeUserMap.values();
		for (List<Long> popularizeUserList : listCollection) {
			totalUserIdList.addAll(popularizeUserList);
		}

		Map<Long, BigDecimal> consumeMap = new HashMap<>();
		List<Map<String, Object>> mapList = new ArrayList<>();
		if (totalUserIdList.size() > 0) {
			mapList = walletHistoryService.sumConsumptionMoney(getStartTime(), System.currentTimeMillis(), BigDecimal.ZERO, totalUserIdList);
		}
		for (Map<String, Object> map : mapList) {
			long userId = Long.parseLong(map.get("userId").toString());
			BigDecimal total = new BigDecimal(map.get("total").toString());
			consumeMap.put(userId, total);
		}
		for (PopularizeUserVO vo : list) {
			List<Long> userIdList = popularizeUserMap.getOrDefault(vo.getUserId(),new ArrayList<>());
			BigDecimal totalConsumeMoney = consumeMap.getOrDefault(vo.getUserId(), BigDecimal.ZERO);
			for (Long userId : userIdList) {
				BigDecimal consumeMoney = consumeMap.getOrDefault(userId, BigDecimal.ZERO);
				totalConsumeMoney = totalConsumeMoney.add(consumeMoney);
			}

			// 下線消費總額
			vo.setTotalConsumeMoney(totalConsumeMoney);
			// 預期最高獎金
			vo.setMaxReward(rewardAmount.multiply(new BigDecimal(String.valueOf(vo.getPopularizeCount()))));
			// 待結算金額
			vo.setToBeSettledMoney(getToBeSettledMoney(fullCondition, totalConsumeMoney, vo.getMaxReward()));
		}
		return page.setRecords(list);
	}

	private BigDecimal getToBeSettledMoney(Integer fullCondition, BigDecimal totalConsumeMoney, BigDecimal maxReward) {
		BigDecimal conditionRewardMoney = maxReward.multiply(MoneyFormatUtils.div(new BigDecimal(String.valueOf(fullCondition)), new BigDecimal("100"), MoneyFormatUtils.CURRENCY_PRECISION));
		BigDecimal toBeSettledMoney = maxReward;
		if (totalConsumeMoney.compareTo(conditionRewardMoney) < 0) {
			toBeSettledMoney = MoneyFormatUtils.div(MoneyFormatUtils.mul(totalConsumeMoney, maxReward, MoneyFormatUtils.CURRENCY_PRECISION), conditionRewardMoney, 0);
		}
		return toBeSettledMoney;
	}

	private Long getStartTime (){
		return DateUtils.getStartTime(LocalDateTime.now().with(TemporalAdjusters.firstDayOfMonth())).toInstant(ZoneOffset.of("+8")).toEpochMilli();
	}

	private QueryWrapper<PopularizeUserDTO> getQueryWrapper (PopularizeUserDTO popularizeUserDTO) {
		return new QueryWrapper<PopularizeUserDTO>()
			.eq(popularizeUserDTO.getUserId() != null, "pu.user_id", popularizeUserDTO.getUserId())
			.like(StringUtils.isNotBlank(popularizeUserDTO.getNickName()), "u.nickName", popularizeUserDTO.getNickName())
			.gt(StringUtils.isNotBlank(popularizeUserDTO.getBegTime()), "pu.create_time", popularizeUserDTO.getBegTime())
			.lt(StringUtils.isNotBlank(popularizeUserDTO.getEndTime()), "pu.create_time", popularizeUserDTO.getEndTime())
			.eq(popularizeUserDTO.getStatus() != null, "pu.status", popularizeUserDTO.getStatus())
			.orderByDesc("pu.create_time");
	}

	@Override
	public List<PopularizeUser> getHasRecommendUserPopularizeUserList() {
		return this.lambdaQuery().gt(PopularizeUser::getPopularizeCount, 0).eq(PopularizeUser::getStatus, IsEnable.enabled.getCode()).list();
	}

	@Override
	public boolean updatePopularizeMoney(Long userId, BigDecimal rewardMoney) {
		return update(Wrappers.<PopularizeUser>lambdaUpdate().eq(PopularizeUser::getUserId, userId).setSql("popularize_money = popularize_money + " + rewardMoney));

	}

	@Override
	public PopularizeUser getPopularizeUser(Long userId) {
		PopularizeUser popularizeUser = new PopularizeUser();
		popularizeUser.setUserId(userId);
		return getOne(new QueryWrapper<>(popularizeUser));
	}

	@Override
	public boolean savePopularUser(PopularizeUser popularizeUser) {
		ImUser user = userService.getById(popularizeUser.getUserId());
		if (user == null) {
			return false;
		}
		PopularizeUser one = getPopularizeUser(popularizeUser.getUserId());
		if (one != null) {
			return false;
		}
		return save(popularizeUser);
	}

	@Override
	public boolean updatePopularUser(PopularizeUser popularizeUser) {
		if (popularizeUser.getStatus().intValue() == IsEnable.notEnabled.getCode()) {
			PopularizeUser one = getById(popularizeUser.getId());
			if (one.getStatus().intValue() == IsEnable.enabled.getCode()) {
				PopularizeRecords records = new PopularizeRecords();
				records.setPopularizeUserId(one.getUserId());
				popularizeRecordsService.remove(new QueryWrapper<>(records));
				popularizeUser.setPopularizeCount(0);
				popularizeUser.setPopularizeMoney(BigDecimal.ZERO);
			}
		}

		return updateById(popularizeUser);
	}
}
