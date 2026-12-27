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
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.ActivityRecordDTO;
import org.springblade.im.activity.entity.ActivityRecord;
import org.springblade.im.activity.enums.PrizeEnum;
import org.springblade.im.activity.vo.ActivityRecordVO;
import org.springblade.im.excel.ActivityRecordExcelVo;
import org.springblade.im.mapper.ActivityRecordMapper;
import org.springblade.im.service.IActivityRecordService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 活动抽奖记录 服务实现类
 *
 * @author BladeX
 * @since 2020-04-27
 */
@Service
public class ActivityRecordServiceImpl extends ServiceImpl<ActivityRecordMapper, ActivityRecord> implements IActivityRecordService {

	@Override
	public IPage<ActivityRecordVO> selectActivityRecordPage(IPage<ActivityRecordVO> page, ActivityRecordDTO activityRecord) {
		QueryWrapper<ActivityRecordVO> queryWrapper = getActivityRecordQw(activityRecord);
		return page.setRecords(baseMapper.selectActivityRecordPage(page, queryWrapper));
	}

	private QueryWrapper<ActivityRecordVO> getActivityRecordQw(ActivityRecordDTO activityRecord) {
		QueryWrapper<ActivityRecordVO> queryWrapper = new QueryWrapper<>();
		queryWrapper
			.like(Func.isNotBlank(activityRecord.getNickName()), "u.nickName", activityRecord.getNickName())
			.like(Func.isNotBlank(activityRecord.getMobile()), "u.mobile", activityRecord.getMobile())
			.like(Func.isNotBlank(activityRecord.getTitle()), "a.title", activityRecord.getTitle())
			.eq(Func.isNotEmpty(activityRecord.getActivityId()), "ar.activity_id", activityRecord.getActivityId())
			.eq(Func.isNotEmpty(activityRecord.getUserId()), "ar.user_id", activityRecord.getUserId())
			.eq(Func.isNotEmpty(activityRecord.getDrawResult()), "ar.draw_result", activityRecord.getDrawResult())
			.between(Func.isNotEmpty(activityRecord.getStartTime()) && Func.isNotEmpty(activityRecord.getEndTime()), "ar.create_time", activityRecord.getStartTime(), activityRecord.getEndTime())
			.orderByDesc("ar.create_time")
		;
		return queryWrapper;
	}

	@Override
	public List<ActivityRecordExcelVo> exportActivityRecord(ActivityRecordDTO activityRecord) {
		QueryWrapper<ActivityRecordVO> queryWrapper = getActivityRecordQw(activityRecord);
		List<ActivityRecordExcelVo> activityRecordExcelVoList = baseMapper.exportActivityRecord(queryWrapper);
		activityRecordExcelVoList.forEach(item -> {
			item.setDrawResult(PrizeEnum.getValue(Func.toInt(item.getDrawResult())));
		});
		return activityRecordExcelVoList;
	}

}
