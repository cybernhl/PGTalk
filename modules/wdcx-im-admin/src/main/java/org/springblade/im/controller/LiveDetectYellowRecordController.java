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
import org.springblade.im.live.entity.LiveDetectYellowRecord;
import org.springblade.im.live.vo.LiveDetectYellowRecordVO;
import org.springblade.im.service.ILiveDetectYellowRecordService;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.Map;

/**
 *  直播鉴黄控制器
 *
 * @author BladeX
 * @since 2021-05-19
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/livedetectyellowrecord")
@Api(value = "直播鉴黄", tags = "直播鉴黄接口")
public class LiveDetectYellowRecordController extends BladeController {

	private final ILiveDetectYellowRecordService liveDetectYellowRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveDetectYellowRecord")
	public R<LiveDetectYellowRecord> detail(LiveDetectYellowRecord liveDetectYellowRecord) {
		LiveDetectYellowRecord detail = liveDetectYellowRecordService.getOne(Condition.getQueryWrapper(liveDetectYellowRecord));
		return R.data(detail);
	}

	/**
	 * 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "直播鉴黄", notes = "传入liveDetectYellowRecord")
	public R<IPage<LiveDetectYellowRecord>> list(@ApiIgnore @RequestParam Map<String, Object> liveDetectYellowRecord, Query query) {
		IPage<LiveDetectYellowRecord> pages = liveDetectYellowRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(liveDetectYellowRecord, LiveDetectYellowRecord.class).orderByDesc("create_time"));
		return R.data(pages);
	}

	/**
	 * 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveDetectYellowRecord")
	public R<IPage<LiveDetectYellowRecordVO>> page(LiveDetectYellowRecordVO liveDetectYellowRecord, Query query) {
		IPage<LiveDetectYellowRecordVO> pages = liveDetectYellowRecordService.selectLiveDetectYellowRecordPage(Condition.getPage(query), liveDetectYellowRecord);
		return R.data(pages);
	}

	/**
	 * 新增 直播鉴黄
	 */
    @ApiLog("新增 直播鉴黄")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveDetectYellowRecord")
	public R save(@Valid @RequestBody LiveDetectYellowRecord liveDetectYellowRecord) {
		return R.status(liveDetectYellowRecordService.save(liveDetectYellowRecord));
	}

	/**
	 * 修改
	 */
    @ApiLog("修改 直播鉴黄记录")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveDetectYellowRecord")
	public R update(@Valid @RequestBody LiveDetectYellowRecord liveDetectYellowRecord) {
		return R.status(liveDetectYellowRecordService.updateById(liveDetectYellowRecord));
	}

	/**
	 * 新增或修改
	 */
    @ApiLog("直播鉴黄处理")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "直播鉴黄处理", notes = "传入liveDetectYellowRecord")
	public R submit(@Valid @RequestBody LiveDetectYellowRecord liveDetectYellowRecord) {
		return liveDetectYellowRecordService.updateDetectYellow(liveDetectYellowRecord);
	}


	/**
	 * 删除
	 */
    @ApiLog("删除 直播鉴黄")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveDetectYellowRecordService.removeByIds(Func.toLongList(ids)));
	}


	@ApiLog("直播停止鉴黄")
	@PostMapping("/stopDetectYellow")
	@ApiOperationSupport(order = 11)
	@ApiOperation(value = "直播停止鉴黄", notes = "传入主播id")
	public R stopDetectYellow(@RequestParam String anchorId) {
		liveDetectYellowRecordService.stopDetectYellow(anchorId);
		return R.status(true);
	}

	@ApiLog("反馈鉴黄结果")
	@PostMapping("/feedback")
	@ApiOperationSupport(order = 11)
	@ApiOperation(value = "反馈鉴黄结果", notes = "传入主播id")
	public R feedback(@Valid @RequestBody LiveDetectYellowRecord liveDetectYellowRecord) {
		return liveDetectYellowRecordService.feedback(liveDetectYellowRecord);
	}
}
