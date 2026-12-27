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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.checkerframework.checker.units.qual.A;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.PopularizeRecordsDTO;
import org.springblade.im.activity.entity.PopularizeActivity;
import org.springblade.im.activity.entity.PopularizeRecords;
import org.springblade.im.activity.entity.PopularizeUser;
import org.springblade.im.activity.vo.PopularizeRecordsVO;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.group.feign.IGroupClient;
import org.springblade.im.mapper.PopularizeRecordsMapper;
import org.springblade.im.service.*;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 服务实现类
 *
 * @author BladeX
 * @since 2021-06-02
 */
@Slf4j
@Service
public class PopularizeRecordsServiceImpl extends ServiceImpl<PopularizeRecordsMapper, PopularizeRecords> implements IPopularizeRecordsService {

	@Autowired
	private IWalletHistoryService walletHistoryService;
	@Autowired
	private IUserService userService;
	@Autowired
	private IPopularizeUserService popularizeUserService;
	@Autowired
	private IGroupClient groupClient;
	@Autowired
	private IPopularizeActivityService popularizeActivityService;

	@Override
	public Map<Long, List<Long>> getPopularizeUser(List<Long> popularizeUserIdList) {
		List<PopularizeRecords> list = list(new QueryWrapper<PopularizeRecords>().in("popularize_user_id", popularizeUserIdList));
		Map<Long, List<Long>> longListMap = new HashMap<>();
		for (PopularizeRecords records : list) {
			Long popularizeUserId = records.getPopularizeUserId();
			Long userId = records.getUserId();
			List<Long> userIdList = longListMap.get(popularizeUserId);
			if (userIdList == null) {
				userIdList = new ArrayList<>();
			}
			userIdList.add(userId);
			longListMap.put(popularizeUserId, userIdList);
		}
		return longListMap;
	}

	@Override
	public IPage<PopularizeRecordsVO> selectPopularizeRecordsPage(IPage<PopularizeRecordsVO> page, PopularizeRecordsDTO popularizeRecords) {
		QueryWrapper<PopularizeRecordsDTO> queryWrapper = getQueryWrapper(popularizeRecords);
		List<PopularizeRecordsVO> popularizeRecordsVOS = baseMapper.selectPopularizeRecordsPage(page, queryWrapper);
		List<Long> userIdList = new ArrayList<>();
		for (PopularizeRecordsVO vo : popularizeRecordsVOS) {
			Long userId = vo.getUserId();
			userIdList.add(userId);
		}
		if (userIdList.size() > 0) {
			Map<Long, BigDecimal> consumeMap = getConsumeMap(userIdList);
			for (PopularizeRecordsVO vo: popularizeRecordsVOS) {
				vo.setTotalConsumeMoney(consumeMap.getOrDefault(vo.getUserId(),BigDecimal.ZERO));
			}
		}
		return page.setRecords(popularizeRecordsVOS);
	}

	@Override
	public List<PopularizeRecords> getPopularizeRecordByEndTime(LocalDateTime dateTime) {
		LocalDateTime endTime = DateUtils.getEndTime(dateTime.with(TemporalAdjusters.lastDayOfMonth()));
		return this.lambdaQuery().le(PopularizeRecords::getCreateTime, endTime).list();
	}

	private QueryWrapper<PopularizeRecordsDTO> getQueryWrapper(PopularizeRecordsDTO popularizeRecordsDTO) {
		return new QueryWrapper<PopularizeRecordsDTO>()
			.eq("r.is_deleted", 0)
			.eq(popularizeRecordsDTO.getUserId() != null, "r.user_id", popularizeRecordsDTO.getUserId())
			.eq(popularizeRecordsDTO.getPopularizeUserId() != null, "r.popularize_user_id", popularizeRecordsDTO.getPopularizeUserId())
			.like(StringUtils.isNotBlank(popularizeRecordsDTO.getNickName()), "u.nickName", popularizeRecordsDTO.getNickName())
			.gt(StringUtils.isNotBlank(popularizeRecordsDTO.getBegTime()), "r.create_time", popularizeRecordsDTO.getBegTime())
			.lt(StringUtils.isNotBlank(popularizeRecordsDTO.getEndTime()), "r.create_time", popularizeRecordsDTO.getEndTime())
			.orderByDesc("r.create_time");
	}

	private Map<Long, BigDecimal> getConsumeMap(List<Long> userIdList) {
		List<Map<String, Object>> list = walletHistoryService.sumConsumptionMoney(null, null, BigDecimal.ZERO, userIdList);
		Map<Long, BigDecimal> data = new HashMap<>();
		for (Map<String, Object> map : list) {
			BigDecimal total = new BigDecimal(map.getOrDefault("total", BigDecimal.ZERO).toString());
			Long userId = Long.parseLong(map.get("userId").toString());
			data.put(userId, total);
		}
		return data;
	}

	public PopularizeRecords getRecords(Long popularizeUserId, Long userId) {
		PopularizeRecords records = new PopularizeRecords();
		records.setPopularizeUserId(popularizeUserId);
		records.setUserId(userId);
		return getOne(new QueryWrapper<>(records));
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public void repairPopularizeRecord(String time) {
		Date date = DateUtils.parse(time, DateUtil.PATTERN_DATETIME);
		List<ImUser> list = userService.lambdaQuery().gt(ImUser::getCreateTime, date.getTime()).inSql(ImUser::getRecommandUserId, "select user_id from im_popularize_user where status = 1").list();
		for (ImUser user : list) {
			Long userId = user.getId();
			Long recommendUserId = user.getRecommandUserId();
			PopularizeUser popularizeUser = popularizeUserService.getPopularizeUser(recommendUserId);
			if (Func.isEmpty(popularizeUser)) {
				return;
			}
			PopularizeRecords popularizeRecords = getRecords(recommendUserId, userId);
			if (popularizeRecords != null) {
				log.error("用戶：{}，推薦人：{}，推薦記錄已存在", userId, recommendUserId);
				continue;
			}
			log.info("用戶：{}，推薦人：{}，生成推薦記錄", userId, recommendUserId);
			// 1. 创建记录
			popularizeRecords = new PopularizeRecords();
			popularizeRecords.setUserId(userId);
			popularizeRecords.setPopularizeUserId(recommendUserId);
			LocalDateTime dateTime = DateUtils.fromDate(new Date(user.getCreateTime()));
			popularizeRecords.setCreateTime(dateTime);
			popularizeRecords.setUpdateTime(dateTime);
			boolean success = save(popularizeRecords);
			if (!success) {
				continue;
			}
			// 2. 更新推广人数
			popularizeUser.setId(popularizeUser.getId());
			popularizeUser.setPopularizeCount(popularizeUser.getPopularizeCount() + 1);
			popularizeUserService.updateById(popularizeUser);
		}
	}

	@Override
	@GlobalTransactional
	public void repairPopularizeJoinGroup(String date) {
		PopularizeActivity activity = popularizeActivityService.getPopularizeActivity();
		if (activity == null){
			log.error("活動未開啓:{}", activity);
			return;
		}
		String[] split = Func.split(date, "~");
		String startTime = split[0];
		String endTime = split[1];
		startTime = startTime + " 00:00:00";
		endTime = endTime + " 00:00:00";
		Date start = DateUtils.parse(startTime, DateUtil.PATTERN_DATETIME);
		Date end = DateUtils.parse(endTime, DateUtil.PATTERN_DATETIME);

		List<Long> list = this.lambdaQuery().eq(PopularizeRecords::getIsDeleted, 0)
			.between(PopularizeRecords::getCreateTime, start, end)
			.list()
			.stream()
			.map(PopularizeRecords::getUserId)
			.collect(Collectors.toList());
		for (Long userId : list) {
			R<Long> groupId = groupClient.inviteJoinGroupPopActivity(userId, activity.getPopGroupLordId(), activity.getPopGroupId(), activity.getPopHeadUrl(), activity.getPopName());
			if (!groupId.isSuccess()){
				log.error("獲取群ID失敗");
				return;
			}
			if (!groupId.getData().equals(activity.getPopGroupId())){
				activity.setPopGroupId(groupId.getData());
				popularizeActivityService.updateById(activity);
			}
		}
	}
}
