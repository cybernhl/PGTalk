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
import lombok.AllArgsConstructor;
import org.springblade.common.constant.RedisKeyConstant;
import org.springblade.core.redis.cache.BladeRedis;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.common.CountType;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.mapper.UserStatisticsCountMapper;
import org.springblade.im.service.IBusinessService;
import org.springblade.im.service.IUserService;
import org.springblade.im.service.IUserStatisticsService;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.entity.UserStatistics;
import org.springblade.im.user.vo.UserStatisticsVO;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Set;

/**
 * 用户登录统计 服务实现类
 *
 * @author BladeX
 * @since 2020-09-07
 */
@Service
@AllArgsConstructor
public class UserStatisticsServiceImpl extends ServiceImpl<UserStatisticsCountMapper, UserStatistics> implements IUserStatisticsService {

	private BladeRedis bladeRedis;

	private IUserService userService;

	private IBusinessService businessService;

	@Override
	public IPage<UserStatisticsVO> selectUserLoginCountPage(IPage<UserStatisticsVO> page, UserStatisticsVO userLoginCount) {
		return page.setRecords(baseMapper.selectUserLoginCountPage(page, userLoginCount));
	}

	@Override
	public void generateSummaryGraphByHour() {

		Date now = DateUtil.now();

		Date date = DateUtil.minusHours(now, 1);

		String format = DateUtil.format(date, "yyyyMMdd:HH");

		String key = RedisKeyConstant.LOGIN_COUNT_HOUR.concat(format);

		Long loginNum = bladeRedis.getRedisTemplate().execute((RedisCallback<Long>) con -> con.bitCount(key.getBytes()));

		saveUserLoginCount(loginNum.intValue(), CountType.PER_HOUR_LOGIN.getValue(), DateUtil.parse(DateUtil.format(date, "yyyy-MM-dd HH:00:00"), DateUtil.PATTERN_DATETIME));

		bladeRedis.del(key);
	}

	@Override
	public void generateSummaryGraphByDay() {

		Date now = DateUtil.now();

		Date date = DateUtil.minusDays(now, 1);

		String format = DateUtil.format(date, "yyyyMMdd");

		String key = RedisKeyConstant.LOGIN_COUNT_DAY.concat(format);

		Long loginNum = bladeRedis.getRedisTemplate().execute((RedisCallback<Long>) con -> con.bitCount(key.getBytes()));

		saveUserLoginCount(loginNum.intValue(), CountType.PER_DAY_LOGIN.getValue(), DateUtil.parse(DateUtil.format(date, "yyyy-MM-dd 00:00:00"), DateUtil.PATTERN_DATETIME));

		bladeRedis.del(key);
	}

	@Override
	public void generateOnlineUserByHour() {

		Date now = DateUtil.now();

		String key = RedisKeyConstant.ONLINE_USER;

		Set<String> keys = bladeRedis.keys(key);

		saveUserLoginCount(keys.size(), CountType.ONLINE_USER.getValue(), now);
	}


	/**
	 * 记录统计
	 *
	 * @author Tyd
	 * @date 2020-09-07 18:54
	 */
	private void saveUserLoginCount(Integer loginNum, Integer type, Date statisticsTime) {
		UserStatistics userLoginCount = new UserStatistics();
		userLoginCount.setNum(loginNum);
		userLoginCount.setStatisticsTime(statisticsTime);
		userLoginCount.setType(type);
		save(userLoginCount);
	}

	@Override
	public List<UserStatisticsVO> selectUserLoginCountByHour() {
		QueryWrapper<UserStatistics> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda()
			.eq(UserStatistics::getType, 0)
			.apply("DATE_FORMAT(statistics_time, '%Y-%m-%d') = {0}", DateUtil.formatDate(DateUtil.now()))
		;
		return baseMapper.selectUserLoginCountByHour(queryWrapper);
	}

	@Override
	public List<UserStatisticsVO> selectUserLoginCountByDay(int type) {
		QueryWrapper<UserStatistics> queryWrapper = new QueryWrapper<>();
		Date now = DateUtil.now();
		queryWrapper.lambda()
			.eq(UserStatistics::getType, type)
			.apply("DATE_FORMAT(statistics_time, '%Y-%m-%d') BETWEEN {0} AND {1}", DateUtil.formatDate(DateUtil.minusDays(now, 7)), DateUtil.formatDate(now))
		;
		return baseMapper.selectUserLoginCountByDay(queryWrapper);
	}

	@Override
	public List<UserStatisticsVO> selectUserLoginCountByHour(int type) {
		QueryWrapper<UserStatistics> queryWrapper = new QueryWrapper<>();
		Date now = DateUtil.now();
		queryWrapper.lambda()
			.eq(UserStatistics::getType, type)
			.ge(UserStatistics::getStatisticsTime, DateUtils.getBeforeDayZeroTime(0))
			.apply("DATE_FORMAT(statistics_time, '%H:%i:%s') BETWEEN {0} AND {1}", DateUtil.formatTime(DateUtils.getBeforeDayZeroTime(0)), DateUtil.formatTime(now))
		;
		return baseMapper.selectUserLoginCountByHour(queryWrapper);
	}

	@Override
	public void generateRegisterCountByDay() {
		QueryWrapper<ImUser> queryWrapper = new QueryWrapper<>();
		Date now = DateUtil.now();
		Date date = DateUtil.minusDays(now, 1);
		long begTime = DateUtils.getBeforeDayZeroTime(1).getTime();
		long endTime = DateUtils.getBeforeDayZeroTime(0).getTime();
		queryWrapper.lambda()
			.ge(true, ImUser::getCreateTime, begTime)
			.lt(true, ImUser::getCreateTime, endTime);
		int count = userService.count(queryWrapper);
		saveUserLoginCount(count, CountType.PER_DAY_REGISTER.getValue(), DateUtil.parse(DateUtil.format(date, "yyyy-MM-dd 00:00:00"), DateUtil.PATTERN_DATETIME));
	}
	@Override
	public void generateBusinessCountByDay() {
		QueryWrapper<Business> queryWrapper = new QueryWrapper<>();
		Date now = DateUtil.now();
		Date date = DateUtil.minusDays(now, 1);
		long begTime = DateUtils.getBeforeDayZeroTime(1).getTime();
		long endTime = DateUtils.getBeforeDayZeroTime(0).getTime();
		queryWrapper.lambda()
			.ge(true, Business::getCreateTime, begTime)
			.lt(true, Business::getCreateTime, endTime);
		int count = businessService.count(queryWrapper);
		saveUserLoginCount(count, CountType.PER_DAY_BUSINESS.getValue(), DateUtil.parse(DateUtil.format(date, "yyyy-MM-dd 00:00:00"), DateUtil.PATTERN_DATETIME));
	}

}
