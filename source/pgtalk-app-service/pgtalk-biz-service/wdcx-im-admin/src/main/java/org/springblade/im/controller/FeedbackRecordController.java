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
package org.springblade.im.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.*;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.operation.entity.FeedbackRecord;
import org.springblade.im.excel.AppFeedbackExcelVo;
import org.springblade.im.excel.TouristFeedbackExcelVo;
import org.springblade.im.service.IFeedbackRecordService;
import org.springblade.im.operation.vo.FeedbackRecordVO;
import org.springblade.im.wrapper.FeedbackRecordWrapper;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 问题反馈记录 控制器
 *
 * @author BladeX
 * @since 2020-04-12
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/feedbackrecord")
@Api(value = "问题反馈记录", tags = "问题反馈记录接口")
public class FeedbackRecordController extends BladeController {

	private IFeedbackRecordService feedbackRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入feedbackRecord")
	public R<FeedbackRecordVO> detail(FeedbackRecord feedbackRecord) {
		FeedbackRecord detail = feedbackRecordService.getOne(Condition.getQueryWrapper(feedbackRecord));
		return R.data(FeedbackRecordWrapper.build().entityVO(detail));
	}

	/**
	 * 分页 问题反馈记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiImplicitParams({
		@ApiImplicitParam(name = "userId_equal", value = "用户id", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "name_like", value = "游客名称", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "phone_like", value = "手机号", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "email_like", value = "邮箱", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "source_equal", value = "来源 0 APP 1 H5", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "type_equal", value = "问题类型", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "device_equal", value = "手机型号 1 安卓 2 苹果", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
	})
	@ApiOperation(value = "问题反馈列表", notes = "传入feedbackRecord")
	public R<IPage<FeedbackRecordVO>> list(@RequestParam Map<String, Object> feedbackRecord, Query query) {
		QueryWrapper<FeedbackRecord> queryWrapper = Condition.getQueryWrapper(feedbackRecord, FeedbackRecord.class);
		queryWrapper.orderByDesc("create_time");
		IPage<FeedbackRecord> pages = feedbackRecordService.page(Condition.getPage(query), queryWrapper);
		return R.data(FeedbackRecordWrapper.build().pageVO(pages));
	}


	/**
	 * 自定义分页 问题反馈记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入feedbackRecord")
	public R<IPage<FeedbackRecordVO>> page(FeedbackRecordVO feedbackRecord, Query query) {
		IPage<FeedbackRecordVO> pages = feedbackRecordService.selectFeedbackRecordPage(Condition.getPage(query), feedbackRecord);
		return R.data(pages);
	}

	/**
	 * 新增 问题反馈记录
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入feedbackRecord")
	public R save(@Valid @RequestBody FeedbackRecord feedbackRecord) {
		return R.status(feedbackRecordService.save(feedbackRecord));
	}

	/**
	 * 修改 问题反馈记录
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入feedbackRecord")
	public R update(@Valid @RequestBody FeedbackRecord feedbackRecord) {
		return R.status(feedbackRecordService.updateById(feedbackRecord));
	}

	/**
	 * 新增或修改 问题反馈记录
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入feedbackRecord")
	public R submit(@Valid @RequestBody FeedbackRecord feedbackRecord) {
		return R.status(feedbackRecordService.saveOrUpdate(feedbackRecord));
	}


	/**
	 * 删除 问题反馈记录
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(feedbackRecordService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/export")
	@ApiOperationSupport(order =4)
	@ApiImplicitParams({
		@ApiImplicitParam(name = "userId_equal", value = "用户id", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "name_like", value = "游客名称", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "phone_like", value = "手机号", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "email_like", value = "邮箱", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "source_equal", value = "来源 0 APP 1 H5", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "type_equal", value = "问题类型", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "device_equal", value = "手机型号 1 安卓 2 苹果", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
	})
	@ApiOperation(value = "导出用戶反饋記錄", notes = "传入rechargeRecord")
	public void export(@RequestParam Map<String, Object> feedbackRecord, HttpServletResponse response){
		QueryWrapper<FeedbackRecord> queryWrapper = Condition.getQueryWrapper(feedbackRecord, FeedbackRecord.class);
		queryWrapper.orderByDesc("create_time");
		List<AppFeedbackExcelVo> list = feedbackRecordService.exportFeedbackRecord(queryWrapper);
		ExcelUtil.export(response, "用戶反饋記錄" + DateUtil.time(), "用戶反饋記錄", list, AppFeedbackExcelVo.class);
	}

	@GetMapping("/exportTouristFeedback")
	@ApiOperationSupport(order =4)
	@ApiImplicitParams({
		@ApiImplicitParam(name = "userId_equal", value = "用户id", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "name_like", value = "游客名称", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "phone_like", value = "手机号", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "email_like", value = "邮箱", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "source_equal", value = "来源 0 APP 1 H5", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "type_equal", value = "问题类型", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "device_equal", value = "手机型号 1 安卓 2 苹果", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
	})
	@ApiOperation(value = "导出游客反饋記錄", notes = "传入rechargeRecord")
	public void exportTouristFeedback(@RequestParam Map<String, Object> feedbackRecord, HttpServletResponse response){
		QueryWrapper<FeedbackRecord> queryWrapper = Condition.getQueryWrapper(feedbackRecord, FeedbackRecord.class);
		queryWrapper.orderByDesc("create_time");
		List<TouristFeedbackExcelVo> list = feedbackRecordService.exportTouristFeedbackRecord(queryWrapper);
		ExcelUtil.export(response, "游客反饋記錄" + DateUtil.time(), "游客反饋記錄", list, TouristFeedbackExcelVo.class);
	}
}
