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
package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.activity.entity.ActivityRecord;
import org.springblade.im.excel.ActivityRecordExcelVo;
import org.springblade.im.activity.vo.ActivityRecordVO;

import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * 活动抽奖记录 Mapper 接口
 *
 * @author BladeX
 * @since 2020-04-27
 */
public interface ActivityRecordMapper extends BaseMapper<ActivityRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param wrapper
	 * @return
	 */
	List<ActivityRecordVO> selectActivityRecordPage(@Param("page") IPage page, @Param(Constants.WRAPPER) Wrapper<ActivityRecordVO> wrapper);

	/**
	 * 導出
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<ActivityRecordExcelVo> exportActivityRecord(@Param(Constants.WRAPPER) QueryWrapper<ActivityRecordVO> queryWrapper);

	/**
	 * 获取活动中奖记录
	 *
	 * @param activityId
	 * @return
	 */
	List<ActivityRecordVO> selectActivityWinningRecord(@Param("activityId") Long activityId);

	List<ActivityRecord> selectByUserId(@Param("userId") Long userId);

	Long selectNumberByActivityId(@Param("activityId") Long activityId);

	Long selectBuyCountRecord(@Param("startTime") Date startTime, @Param("endTime") Date endTime, @Param("activityId") Long activityId, @Param("userId") Long userId);

	Long selectImActivityRecord(@Param("startTime") Date startTime, @Param("endTime") Date endTime, @Param("activityId") Long activityId, @Param("userId") Long userId);

	List<Map<String,Object>> selectActivityRecordList(@Param("activityId") Long activityId);
}
