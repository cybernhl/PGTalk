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
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.RecommendActivityRecord;
import org.springblade.im.service.IRecommendActivityRecordService;
import org.springblade.im.activity.vo.RecommendActivityRecordVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 推荐活动記錄 控制器
 *
 * @author BladeX
 * @since 2020-10-21
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/recommendactivityrecord")
@Api(value = "推荐活动記錄", tags = "推荐活动記錄接口")
public class RecommendActivityRecordController extends BladeController {

	private final IRecommendActivityRecordService recommendActivityRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入recommendActivityRecord")
	public R<RecommendActivityRecord> detail(RecommendActivityRecord recommendActivityRecord) {
		RecommendActivityRecord detail = recommendActivityRecordService.getOne(Condition.getQueryWrapper(recommendActivityRecord));
		return R.data(detail);
	}

	/**
	 * 分页 推荐活动記錄
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入recommendActivityRecord")
	public R<IPage<RecommendActivityRecord>> list(RecommendActivityRecord recommendActivityRecord, Query query) {
		IPage<RecommendActivityRecord> pages = recommendActivityRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(recommendActivityRecord));
		return R.data(pages);
	}

	/**
	 * 自定义分页 推荐活动記錄
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入recommendActivityRecord")
	public R<IPage<RecommendActivityRecordVO>> page(RecommendActivityRecordVO recommendActivityRecord, Query query) {
		IPage<RecommendActivityRecordVO> pages = recommendActivityRecordService.selectRecommendActivityRecordPage(Condition.getPage(query), recommendActivityRecord);
		return R.data(pages);
	}

	/**
	 * 新增 推荐活动記錄
	 */
    @ApiLog("新增 推荐活动記錄")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入recommendActivityRecord")
	public R save(@Valid @RequestBody RecommendActivityRecord recommendActivityRecord) {
		return R.status(recommendActivityRecordService.save(recommendActivityRecord));
	}

	/**
	 * 修改 推荐活动記錄
	 */
    @ApiLog("修改 推荐活动記錄")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入recommendActivityRecord")
	public R update(@Valid @RequestBody RecommendActivityRecord recommendActivityRecord) {
		return R.status(recommendActivityRecordService.updateById(recommendActivityRecord));
	}

	/**
	 * 新增或修改 推荐活动記錄
	 */
    @ApiLog("新增或修改 推荐活动記錄")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入recommendActivityRecord")
	public R submit(@Valid @RequestBody RecommendActivityRecord recommendActivityRecord) {
		return R.status(recommendActivityRecordService.saveOrUpdate(recommendActivityRecord));
	}


	/**
	 * 删除 推荐活动記錄
	 */
    @ApiLog("删除 推荐活动記錄")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(recommendActivityRecordService.removeByIds(Func.toLongList(ids)));
	}


}
