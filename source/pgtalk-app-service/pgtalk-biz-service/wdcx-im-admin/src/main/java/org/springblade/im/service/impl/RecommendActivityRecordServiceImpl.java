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
import lombok.AllArgsConstructor;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.activity.entity.RecommendActivityRecord;
import org.springblade.im.mapper.RecommendActivityRecordMapper;
import org.springblade.im.service.IRecommendActivityRecordService;
import org.springblade.im.activity.vo.RecommendActivityRecordVO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 推荐活动記錄 服务实现类
 *
 * @author BladeX
 * @since 2020-10-21
 */
@Service
@AllArgsConstructor
public class RecommendActivityRecordServiceImpl extends ServiceImpl<RecommendActivityRecordMapper, RecommendActivityRecord> implements IRecommendActivityRecordService {

	@Override
	public IPage<RecommendActivityRecordVO> selectRecommendActivityRecordPage(IPage<RecommendActivityRecordVO> page, RecommendActivityRecordVO recommendActivityRecord) {
		return page.setRecords(baseMapper.selectRecommendActivityRecordPage(page, recommendActivityRecord));
	}

	@Override
	public RecommendActivityRecord getRecommendActivityRecord(Long activityId, Long userId, Long recommendUserId) {
		return this.lambdaQuery().eq(RecommendActivityRecord::getActivityId, activityId)
			.eq(RecommendActivityRecord::getUserId, userId)
			.eq(RecommendActivityRecord::getRecommendUserId, recommendUserId)
			.one();
	}

	@Override
	public void saveRecommendActivityRecord(Long activityId, String title, Long userId, Long recommendUserId, Integer level, BigDecimal giveBackAmount, BigDecimal giveBackLimit, String associateId) {
		RecommendActivityRecord recommendActivityRecord = new RecommendActivityRecord();
		recommendActivityRecord.setActivityId(activityId);
		recommendActivityRecord.setTitle(title);
		recommendActivityRecord.setUserId(userId);
		recommendActivityRecord.setRecommendUserId(recommendUserId);
		recommendActivityRecord.setLevel(level);
		recommendActivityRecord.setGiveBackAmount(giveBackAmount);
		recommendActivityRecord.setGiveBackLimit(giveBackLimit);
		recommendActivityRecord.setAssociateId(associateId);
		recommendActivityRecord.setCreateTime(DateUtil.now());
		recommendActivityRecord.setUpdateTime(DateUtil.now());
		this.save(recommendActivityRecord);
	}
}
