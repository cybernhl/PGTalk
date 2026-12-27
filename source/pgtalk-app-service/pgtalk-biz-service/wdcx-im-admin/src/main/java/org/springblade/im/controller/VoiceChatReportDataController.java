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
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import lombok.AllArgsConstructor;
import javax.validation.Valid;

import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.live.entity.VoiceChatReportData;
import org.springblade.im.live.vo.VoiceChatReportDataVO;
import org.springframework.web.bind.annotation.*;
import org.springblade.im.service.IVoiceChatReportDataService;
import org.springblade.core.boot.ctrl.BladeController;

/**
 *  控制器
 *
 * @author BladeX
 * @since 2021-07-15
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/voicechatreportdata")
@Api(value = "", tags = "声聊统计数据")
public class VoiceChatReportDataController extends BladeController {

	private final IVoiceChatReportDataService voiceChatReportDataService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入voiceChatReportData")
	public R<VoiceChatReportData> detail(VoiceChatReportData voiceChatReportData) {
		VoiceChatReportData detail = voiceChatReportDataService.getOne(Condition.getQueryWrapper(voiceChatReportData));
		return R.data(detail);
	}

	/**
	 * 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入voiceChatReportData")
	public R<IPage<VoiceChatReportData>> list(VoiceChatReportData voiceChatReportData, Query query) {
		IPage<VoiceChatReportData> pages = voiceChatReportDataService.page(Condition.getPage(query), Condition.getQueryWrapper(voiceChatReportData));
		return R.data(pages);
	}

	/**
	 * 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入voiceChatReportData")
	public R<IPage<VoiceChatReportDataVO>> page(VoiceChatReportDataVO voiceChatReportData, Query query) {
		IPage<VoiceChatReportDataVO> pages = voiceChatReportDataService.selectVoiceChatReportDataPage(Condition.getPage(query), voiceChatReportData);
		return R.data(pages);
	}

	/**
	 * 新增
	 */
    @ApiLog("新增 ")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入voiceChatReportData")
	public R save(@Valid @RequestBody VoiceChatReportData voiceChatReportData) {
		return R.status(voiceChatReportDataService.save(voiceChatReportData));
	}

	/**
	 * 修改
	 */
    @ApiLog("修改 ")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入voiceChatReportData")
	public R update(@Valid @RequestBody VoiceChatReportData voiceChatReportData) {
		return R.status(voiceChatReportDataService.updateById(voiceChatReportData));
	}

	/**
	 * 新增或修改
	 */
    @ApiLog("新增或修改 ")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入voiceChatReportData")
	public R submit(@Valid @RequestBody VoiceChatReportData voiceChatReportData) {
		return R.status(voiceChatReportDataService.saveOrUpdate(voiceChatReportData));
	}


	/**
	 * 删除
	 */
    @ApiLog("删除 ")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(voiceChatReportDataService.removeByIds(Func.toLongList(ids)));
	}


}
