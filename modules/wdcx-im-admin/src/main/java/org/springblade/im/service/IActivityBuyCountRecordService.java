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

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.activity.entity.ActivityBuyCountRecord;
import org.springblade.im.excel.ActivityBuyCountRecordExcelVo;
import org.springblade.im.activity.vo.ActivityBuyCountRecordVO;

import java.util.List;

/**
 * 活动购买次数记录 服务类
 *
 * @author BladeX
 * @since 2020-06-03
 */
public interface IActivityBuyCountRecordService extends IService<ActivityBuyCountRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param activityBuyCountRecord
	 * @return
	 */
	IPage<ActivityBuyCountRecordVO> selectActivityBuyCountRecordPage(IPage<ActivityBuyCountRecordVO> page, ActivityBuyCountRecordVO activityBuyCountRecord);

	/**
	 * 导出
	 * @param queryWrapper
	 * @return
	 */
    List<ActivityBuyCountRecordExcelVo> exportActivityBuyCountRecord(Wrapper<ActivityBuyCountRecord> queryWrapper);
}
