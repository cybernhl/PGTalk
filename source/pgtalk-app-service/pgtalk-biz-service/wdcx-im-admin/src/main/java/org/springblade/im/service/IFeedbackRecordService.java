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
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import com.baomidou.mybatisplus.extension.service.IService;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.operation.entity.FeedbackRecord;
import org.springblade.im.excel.AppFeedbackExcelVo;
import org.springblade.im.excel.TouristFeedbackExcelVo;
import org.springblade.im.operation.vo.FeedbackRecordVO;

import java.util.List;

/**
 * 问题反馈记录 服务类
 *
 * @author BladeX
 * @since 2020-04-12
 */
public interface IFeedbackRecordService extends IService<FeedbackRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param feedbackRecord
	 * @return
	 */
	IPage<FeedbackRecordVO> selectFeedbackRecordPage(IPage<FeedbackRecordVO> page, FeedbackRecordVO feedbackRecord);

	/**
	 * 導出
	 * @param queryWrapper
	 * @return
	 */
	List<AppFeedbackExcelVo> exportFeedbackRecord(QueryWrapper<FeedbackRecord> queryWrapper);

	/**
	 * 導出
	 *
	 * @param queryWrapper
	 * @return
	 */
	List<TouristFeedbackExcelVo> exportTouristFeedbackRecord(@Param(Constants.WRAPPER) Wrapper<FeedbackRecord> queryWrapper);
}
