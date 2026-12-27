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

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.RegisterActivityRecordDTO;
import org.springblade.im.activity.entity.RegisterActivityRecord;
import org.springblade.im.activity.vo.RegisterActivityRecordVO;
import org.springblade.im.mapper.RegisterActivityRecordMapper;
import org.springblade.im.service.IRegisterActivityRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 注册活动记录 服务实现类
 *
 * @author BladeX
 * @since 2020-09-18
 */
@AllArgsConstructor
@Slf4j
@Service
public class RegisterActivityRecordServiceImpl extends ServiceImpl<RegisterActivityRecordMapper, RegisterActivityRecord> implements IRegisterActivityRecordService {

	@Override
	public IPage<RegisterActivityRecordVO> selectRegisterActivityRecordPage(IPage<RegisterActivityRecordVO> page, RegisterActivityRecordDTO registerActivityRecord) {
		return page.setRecords(baseMapper.selectRegisterActivityRecordPage(page,
			Wrappers.<RegisterActivityRecord>query()
				.eq(Func.isNotEmpty(registerActivityRecord.getUserId()), "rar.user_id", registerActivityRecord.getUserId())
				.eq(Func.isNotEmpty(registerActivityRecord.getRecommendId()), "rar.recommend_id", registerActivityRecord.getRecommendId())
				.eq(Func.isNotEmpty(registerActivityRecord.getActivityId()), "rar.activity_id", registerActivityRecord.getActivityId())
				.eq(Func.isNotEmpty(registerActivityRecord.getActivityType()), "rar.activity_type", registerActivityRecord.getActivityType())
				.between(Func.isNotEmpty(registerActivityRecord.getStartTime()) && Func.isNotEmpty(registerActivityRecord.getEndTime()), "rar.create_time", registerActivityRecord.getStartTime(), registerActivityRecord.getEndTime())
				.orderByDesc("rar.create_time")
		));
	}

	/**
	 * 保存注册赠送记录
	 *
	 * @param activityId
	 * @param userId
	 * @param recommendId
	 * @param amount
	 * @param associateId
	 */
	@Override
	public void saveRegisterActivityRecord(Long activityId, Long userId, Long recommendId, BigDecimal amount, String associateId, Integer activityType,Integer giftType) {
		RegisterActivityRecord registerActivityRecord = new RegisterActivityRecord();
		registerActivityRecord.setActivityId(activityId);
		registerActivityRecord.setUserId(userId);
		registerActivityRecord.setRecommendId(recommendId);
		registerActivityRecord.setAmount(amount);
		registerActivityRecord.setAssociateId(associateId);
		registerActivityRecord.setGiftType(giftType);
		registerActivityRecord.setActivityType(activityType);
		this.save(registerActivityRecord);
	}



	@Override
	public boolean hasRecommend(Long recommendId, Long userId, Long activityId) {
		return this.lambdaQuery()
			.eq(RegisterActivityRecord::getActivityId, activityId)
			.eq(RegisterActivityRecord::getUserId, userId)
			.eq(RegisterActivityRecord::getRecommendId, recommendId).oneOpt().isPresent();
	}

	@Override
	public BigDecimal getTotalBackAmount(Long activityId, Long recommendId) {
		LambdaQueryWrapper<RegisterActivityRecord> queryWrapper = Wrappers.<RegisterActivityRecord>query().select("IFNULL(sum(amount), 0) as total").lambda().eq(RegisterActivityRecord::getActivityId, activityId).eq(RegisterActivityRecord::getRecommendId, recommendId);
		Map<String, Object> map = this.getMap(queryWrapper);
		return new BigDecimal(map.get("total").toString());
	}

}
