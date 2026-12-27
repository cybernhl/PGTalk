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
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.*;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.RegisterActivityRecordDTO;
import org.springblade.im.activity.entity.RecommendActivityRecord;
import org.springblade.im.activity.entity.RegisterActivityRecord;
import org.springblade.im.service.IRegisterActivityRecordService;
import org.springblade.im.activity.vo.RegisterActivityRecordVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.math.BigDecimal;
import java.util.Map;

/**
 * 注册活动记录 控制器
 *
 * @author BladeX
 * @since 2020-09-18
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/registeractivityrecord")
@Api(value = "注册活动记录", tags = "注册活动记录接口")
public class RegisterActivityRecordController extends BladeController {

	private final IRegisterActivityRecordService registerActivityRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入registerActivityRecord")
	public R<RegisterActivityRecord> detail(RegisterActivityRecord registerActivityRecord) {
		RegisterActivityRecord detail = registerActivityRecordService.getOne(Condition.getQueryWrapper(registerActivityRecord));
		return R.data(detail);
	}

	/**
	 * 分页 注册活动记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "注册赠送记录列表", notes = "传入registerActivityRecord")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "activityId", value = "活動ID", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "activityType", value = "活动类型: 1: 赠送给注册用户 2. 赠送给邀请人", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "userId", value = "用户ID", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "recommendId", value = "推荐人ID", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "startTime", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "endTime", value = "结束时间", paramType = "query", dataType = "string"),
	})
	public R<IPage<RegisterActivityRecordVO>> list(RegisterActivityRecordDTO registerActivityRecord, Query query) {
		IPage<RegisterActivityRecordVO> pages = registerActivityRecordService.selectRegisterActivityRecordPage(Condition.getPage(query), registerActivityRecord);
		return R.data(pages);
	}

	/**
	 * 新增 注册活动记录
	 */
    @ApiLog("新增 注册活动记录")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入registerActivityRecord")
	public R save(@Valid @RequestBody RegisterActivityRecord registerActivityRecord) {
		return R.status(registerActivityRecordService.save(registerActivityRecord));
	}

	/**
	 * 修改 注册活动记录
	 */
    @ApiLog("修改 注册活动记录")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入registerActivityRecord")
	public R update(@Valid @RequestBody RegisterActivityRecord registerActivityRecord) {
		return R.status(registerActivityRecordService.updateById(registerActivityRecord));
	}

	/**
	 * 新增或修改 注册活动记录
	 */
    @ApiLog("新增或修改 注册活动记录")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入registerActivityRecord")
	public R submit(@Valid @RequestBody RegisterActivityRecord registerActivityRecord) {
		return R.status(registerActivityRecordService.saveOrUpdate(registerActivityRecord));
	}


	/**
	 * 删除 注册活动记录
	 */
    @ApiLog("删除 注册活动记录")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(registerActivityRecordService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/countGiftsNumber")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "統計贈送數量", notes = "传入activityId")
	public R countGiftsNumber(Long activityId) {
		Map<String, Object> map = registerActivityRecordService.getMap(Wrappers.<RegisterActivityRecord>query().select("IFNULL(sum(amount),0) AS total ")
			.lambda().eq(Func.isNotEmpty(activityId), RegisterActivityRecord::getActivityId, activityId)
			.eq(RegisterActivityRecord::getGiftType, 1)
		);
		return R.data(map.getOrDefault("total", "0"));
	}
}
