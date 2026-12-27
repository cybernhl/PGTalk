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
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.ActivityBuyCountRecord;
import org.springblade.im.excel.ActivityBuyCountRecordExcelVo;
import org.springblade.im.service.IActivityBuyCountRecordService;
import org.springblade.im.activity.vo.ActivityBuyCountRecordVO;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 活动购买次数记录 控制器
 *
 * @author BladeX
 * @since 2020-06-03
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/activitybuycountrecord")
@Api(value = "活动购买次数记录", tags = "活动购买次数记录接口")
public class ActivityBuyCountRecordController extends BladeController {

	private IActivityBuyCountRecordService activityBuyCountRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入activityBuyCountRecord")
	public R<ActivityBuyCountRecord> detail(ActivityBuyCountRecord activityBuyCountRecord) {
		ActivityBuyCountRecord detail = activityBuyCountRecordService.getOne(Condition.getQueryWrapper(activityBuyCountRecord));
		return R.data(detail);
	}

	/**
	 * 分页 活动购买次数记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "活动购买次数记录", notes = "传入activityBuyCountRecord")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "userId_equal", value = "用户id", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "activityId_equal", value = "开奖编号", paramType = "query", dataType = "long"),
	})
	public R<IPage<ActivityBuyCountRecord>> list(@ApiIgnore @RequestParam Map<String, Object> activityBuyCountRecord, Query query) {
		IPage<ActivityBuyCountRecord> pages = activityBuyCountRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(activityBuyCountRecord, ActivityBuyCountRecord.class).lambda().orderByDesc(ActivityBuyCountRecord::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 活动购买次数记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入activityBuyCountRecord")
	public R<IPage<ActivityBuyCountRecordVO>> page(ActivityBuyCountRecordVO activityBuyCountRecord, Query query) {
		IPage<ActivityBuyCountRecordVO> pages = activityBuyCountRecordService.selectActivityBuyCountRecordPage(Condition.getPage(query), activityBuyCountRecord);
		return R.data(pages);
	}

	/**
	 * 新增 活动购买次数记录
	 */
    @ApiLog("新增 活动购买次数记录")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入activityBuyCountRecord")
	public R save(@Valid @RequestBody ActivityBuyCountRecord activityBuyCountRecord) {
		return R.status(activityBuyCountRecordService.save(activityBuyCountRecord));
	}

	/**
	 * 修改 活动购买次数记录
	 */
    @ApiLog("修改 活动购买次数记录")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入activityBuyCountRecord")
	public R update(@Valid @RequestBody ActivityBuyCountRecord activityBuyCountRecord) {
		return R.status(activityBuyCountRecordService.updateById(activityBuyCountRecord));
	}

	/**
	 * 新增或修改 活动购买次数记录
	 */
    @ApiLog("新增或修改 活动购买次数记录")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入activityBuyCountRecord")
	public R submit(@Valid @RequestBody ActivityBuyCountRecord activityBuyCountRecord) {
		return R.status(activityBuyCountRecordService.saveOrUpdate(activityBuyCountRecord));
	}


	/**
	 * 删除 活动购买次数记录
	 */
    @ApiLog("删除 活动购买次数记录")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(activityBuyCountRecordService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/export")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "导出活动购买次数记录", notes = "传入activityBuyCountRecord")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "userId_equal", value = "用户id", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "activityId_equal", value = "开奖编号", paramType = "query", dataType = "long"),
	})
	public void export(@ApiIgnore @RequestParam Map<String, Object> activityBuyCountRecord, HttpServletResponse response) {
		QueryWrapper<ActivityBuyCountRecord> queryWrapper = Condition.getQueryWrapper(activityBuyCountRecord, ActivityBuyCountRecord.class);
		List<ActivityBuyCountRecordExcelVo> list = activityBuyCountRecordService.exportActivityBuyCountRecord(queryWrapper);
		ExcelUtil.export(response, "活动购买次数記錄" + DateUtil.time(), "活动购买次数記錄", list, ActivityBuyCountRecordExcelVo.class);
	}
}
