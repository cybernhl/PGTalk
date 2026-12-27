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
package org.springblade.im.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.activity.entity.RecommendActivityRecord;
import org.springblade.im.activity.vo.RecommendActivityRecordVO;

import java.math.BigDecimal;

/**
 * 推荐活动記錄 服务类
 *
 * @author BladeX
 * @since 2020-10-21
 */
public interface IRecommendActivityRecordService extends IService<RecommendActivityRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param recommendActivityRecord
	 * @return
	 */
	IPage<RecommendActivityRecordVO> selectRecommendActivityRecordPage(IPage<RecommendActivityRecordVO> page, RecommendActivityRecordVO recommendActivityRecord);

	/**
	 * 是否在某个活动时间拿过奖励
	 * @param activityId
	 * @param userId
	 * @param recommendUserId
	 * @return
	 */
	RecommendActivityRecord getRecommendActivityRecord(Long activityId, Long userId, Long recommendUserId);

	/**
	 * 保存推荐奖记录
	 * @param activityId
	 * @param title
	 * @param userId
	 * @param recommendUserId
	 * @param level
	 * @param giveBackAmount
	 * @param associateId
	 */
	void saveRecommendActivityRecord(Long activityId, String title, Long userId, Long recommendUserId, Integer level, BigDecimal giveBackAmount, BigDecimal giveBackLimit, String associateId);
}
