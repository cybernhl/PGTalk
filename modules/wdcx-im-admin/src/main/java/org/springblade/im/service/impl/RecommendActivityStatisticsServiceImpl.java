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
import org.joda.time.DateTime;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.RecommendActivityStatisticsDTO;
import org.springblade.im.activity.entity.RecommendActivityStatistics;
import org.springblade.im.mapper.RecommendActivityStatisticsMapper;
import org.springblade.im.service.IRecommendActivityStatisticsService;
import org.springblade.im.activity.vo.RecommendActivityStatisticsVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * 推荐活动統計 服务实现类
 *
 * @author BladeX
 * @since 2020-10-21
 */
@Service
public class RecommendActivityStatisticsServiceImpl extends ServiceImpl<RecommendActivityStatisticsMapper, RecommendActivityStatistics> implements IRecommendActivityStatisticsService {

	@Override
	public IPage<RecommendActivityStatisticsVO> selectRecommendActivityStatisticsPage(IPage<RecommendActivityStatisticsVO> page, RecommendActivityStatisticsDTO recommendActivityStatistics) {
		QueryWrapper<RecommendActivityStatistics> queryWrapper = new QueryWrapper<>();
		queryWrapper
			.lambda()
			.eq(Func.isNotEmpty(recommendActivityStatistics.getUserId()), RecommendActivityStatistics::getUserId, recommendActivityStatistics.getUserId())
			.between(Func.isNotEmpty(recommendActivityStatistics.getStartTime()) && Func.isNotEmpty(recommendActivityStatistics.getEndTime()), RecommendActivityStatistics::getCreateTime, recommendActivityStatistics.getStartTime(), recommendActivityStatistics.getEndTime())
			.groupBy(RecommendActivityStatistics::getUserId)
			.orderByDesc(RecommendActivityStatistics::getCreateTime)
		;
		return page.setRecords(baseMapper.selectRecommendActivityStatisticsPage(page, queryWrapper));
	}

	public RecommendActivityStatistics getRecommendActivityStatistics(Long userId) {
		String now = DateTime.now().toString(DateUtil.PATTERN_DATE);
		return this.lambdaQuery().eq(RecommendActivityStatistics::getUserId, userId).apply("DATE_FORMAT(create_time,'%Y-%m-%d') = {0}", now).one();
	}



	/**
	 * 累計回饋
	 * @param userId
	 * @param level
	 * @param amount
	 */
	@Override
	@RedisLock(value = "RecommendedActivityStatisticsLock:", param = "#userId")
	public void processingRecommendedActivityStatistics(Long userId, Integer level, BigDecimal amount) {

		RecommendActivityStatistics recommendActivityStatistics = getRecommendActivityStatistics(userId);
		if (Objects.isNull(recommendActivityStatistics)) {
			recommendActivityStatistics = new RecommendActivityStatistics();
			recommendActivityStatistics.setOneRecommendNum(0);
			recommendActivityStatistics.setTwoRecommendNum(0);
			recommendActivityStatistics.setThirdRecommendNum(0);
			recommendActivityStatistics.setUserId(userId);
			recommendActivityStatistics.setCreateTime(DateUtil.now());
			recommendActivityStatistics.setOneGiveBackAmount(BigDecimal.ZERO);
			recommendActivityStatistics.setTwoGiveBackAmount(BigDecimal.ZERO);
			recommendActivityStatistics.setThirdGiveBackAmount(BigDecimal.ZERO);
			recommendActivityStatistics.setGiveBackTotal(BigDecimal.ZERO);
		}
		if (1 == level) {
			recommendActivityStatistics.setOneGiveBackAmount(amount.add(recommendActivityStatistics.getOneGiveBackAmount()));
		} else if (2 == level) {
			recommendActivityStatistics.setTwoGiveBackAmount(amount.add(recommendActivityStatistics.getTwoGiveBackAmount()));
		} else if (3 == level) {
			recommendActivityStatistics.setThirdGiveBackAmount(amount.add(recommendActivityStatistics.getThirdGiveBackAmount()));
		}
		recommendActivityStatistics.setGiveBackTotal(amount.add(recommendActivityStatistics.getGiveBackTotal()));
		recommendActivityStatistics.setUpdateTime(DateUtil.now());
		saveOrUpdate(recommendActivityStatistics);
	}

}
