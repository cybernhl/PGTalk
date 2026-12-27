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

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.ActivityRecordDTO;
import org.springblade.im.activity.entity.ActivityRecord;
import org.springblade.im.excel.ActivityRecordExcelVo;
import org.springblade.im.service.IActivityRecordService;
import org.springblade.im.activity.vo.ActivityRecordVO;
import org.springblade.im.wrapper.ActivityRecordWrapper;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 活动抽奖记录 控制器
 *
 * @author BladeX
 * @since 2020-04-27
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/activityrecord")
@Api(value = "活动抽奖记录", tags = "活动抽奖记录接口")
public class ActivityRecordController extends BladeController {

	private IActivityRecordService activityRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入activityRecord")
	public R<ActivityRecordVO> detail(ActivityRecord activityRecord) {
		ActivityRecord detail = activityRecordService.getOne(Condition.getQueryWrapper(activityRecord));
		return R.data(ActivityRecordWrapper.build().entityVO(detail));
	}

	/**
	 * 分页 活动抽奖记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入activityRecord")
	public R<IPage<ActivityRecordVO>> list(ActivityRecord activityRecord, Query query) {
		IPage<ActivityRecord> pages = activityRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(activityRecord));
		return R.data(ActivityRecordWrapper.build().pageVO(pages));
	}


	/**
	 * 自定义分页 活动抽奖记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "活动抽奖记录", notes = "传入activityRecord")
	public R<IPage<ActivityRecordVO>> page(ActivityRecordDTO activityRecord, Query query) {
		IPage<ActivityRecordVO> pages = activityRecordService.selectActivityRecordPage(Condition.getPage(query), activityRecord);
		return R.data(pages);
	}

	/**
	 * 新增 活动抽奖记录
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入activityRecord")
	public R save(@Valid @RequestBody ActivityRecord activityRecord) {
		return R.status(activityRecordService.save(activityRecord));
	}

	/**
	 * 修改 活动抽奖记录
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入activityRecord")
	public R update(@Valid @RequestBody ActivityRecord activityRecord) {
		return R.status(activityRecordService.updateById(activityRecord));
	}

	/**
	 * 新增或修改 活动抽奖记录
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入activityRecord")
	public R submit(@Valid @RequestBody ActivityRecord activityRecord) {
		return R.status(activityRecordService.saveOrUpdate(activityRecord));
	}


	/**
	 * 删除 活动抽奖记录
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(activityRecordService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/export")
	@ApiOperationSupport(order =4)
	@ApiOperation(value = "导出抽獎記錄", notes = "传入activityRecord")
	public void export(ActivityRecordDTO activityRecord, HttpServletResponse response){
		List<ActivityRecordExcelVo> list = activityRecordService.exportActivityRecord(activityRecord);
		ExcelUtil.export(response, "抽獎記錄" + DateUtil.time(), "抽獎記錄", list, ActivityRecordExcelVo.class);
	}
}
