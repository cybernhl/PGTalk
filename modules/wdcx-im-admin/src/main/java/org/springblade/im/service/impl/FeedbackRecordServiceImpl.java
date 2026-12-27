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

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.operation.entity.FeedbackRecord;
import org.springblade.im.excel.AppFeedbackExcelVo;
import org.springblade.im.excel.TouristFeedbackExcelVo;
import org.springblade.im.mapper.FeedbackRecordMapper;
import org.springblade.im.service.IFeedbackRecordService;
import org.springblade.im.operation.vo.FeedbackRecordVO;
import org.springblade.system.cache.DictCache;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 问题反馈记录 服务实现类
 *
 * @author BladeX
 * @since 2020-04-12
 */
@Service
public class FeedbackRecordServiceImpl extends ServiceImpl<FeedbackRecordMapper, FeedbackRecord> implements IFeedbackRecordService {

	@Override
	public IPage<FeedbackRecordVO> selectFeedbackRecordPage(IPage<FeedbackRecordVO> page, FeedbackRecordVO feedbackRecord) {
		return page.setRecords(baseMapper.selectFeedbackRecordPage(page, feedbackRecord));
	}

	@Override
	public List<AppFeedbackExcelVo> exportFeedbackRecord(QueryWrapper<FeedbackRecord> queryWrapper) {
		List<AppFeedbackExcelVo> feedbackExcelVoList = baseMapper.exportFeedbackRecord(queryWrapper);
		feedbackExcelVoList.forEach(feedback -> {
			feedback.setType(DictCache.getValue("feedback_type", feedback.getType()));
			feedback.setDevice(DictCache.getValue("feedback_device", feedback.getDevice()));
		});
		return feedbackExcelVoList;
	}

	@Override
	public List<TouristFeedbackExcelVo> exportTouristFeedbackRecord(Wrapper<FeedbackRecord> queryWrapper) {
		List<TouristFeedbackExcelVo> feedbackExcelVoList = baseMapper.exportTouristFeedbackRecord(queryWrapper);
		feedbackExcelVoList.forEach(feedback -> {
			feedback.setType(DictCache.getValue("feedback_type", feedback.getType()));
			feedback.setDevice(DictCache.getValue("feedback_device", feedback.getDevice()));
		});
		return feedbackExcelVoList;
	}
}
