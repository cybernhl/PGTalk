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
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.activity.entity.ActivityBuyCountRecord;
import org.springblade.im.activity.vo.ActivityBuyCountRecordVO;
import org.springblade.im.excel.ActivityBuyCountRecordExcelVo;

import java.util.Date;
import java.util.List;

/**
 * 活动购买次数记录 Mapper 接口
 *
 * @author BladeX
 * @since 2020-06-03
 */
public interface ActivityBuyCountRecordMapper extends BaseMapper<ActivityBuyCountRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param activityBuyCountRecord
	 * @return
	 */
	List<ActivityBuyCountRecordVO> selectActivityBuyCountRecordPage(IPage page, ActivityBuyCountRecordVO activityBuyCountRecord);

	/**
	 * 导出
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<ActivityBuyCountRecordExcelVo> exportActivityBuyCountRecord(@Param(Constants.WRAPPER) Wrapper<ActivityBuyCountRecord> queryWrapper);

	Long selectActivityBuyCountRecordCount(@Param("startTime") Date startTime, @Param("endTime") Date endTime, @Param("activityId") Long activityId, @Param("userId") Long userId);

}
