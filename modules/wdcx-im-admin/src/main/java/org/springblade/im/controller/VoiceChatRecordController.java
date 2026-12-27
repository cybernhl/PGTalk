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
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.live.dto.VoiceChatRecordSearchDTO;
import org.springblade.im.live.entity.VoiceChatRecord;
import org.springblade.im.model.excel.VoiceChatRecordExcelVo;
import org.springblade.im.service.IVoiceChatRecordService;
import org.springblade.im.live.vo.VoiceChatRecordVO;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 声聊记录 控制器
 *
 * @author BladeX
 * @since 2021-03-23
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/voicechatrecord")
@Api(value = "声聊记录", tags = "声聊记录接口")
public class VoiceChatRecordController extends BladeController {

	private final IVoiceChatRecordService voiceChatRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入voiceChatRecord")
	public R<VoiceChatRecord> detail(VoiceChatRecord voiceChatRecord) {
		VoiceChatRecord detail = voiceChatRecordService.getOne(Condition.getQueryWrapper(voiceChatRecord));
		return R.data(detail);
	}

	/**
	 * 分页 声聊记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入voiceChatRecord")
	public R<IPage<VoiceChatRecord>> list(VoiceChatRecord voiceChatRecord, Query query) {
		IPage<VoiceChatRecord> pages = voiceChatRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(voiceChatRecord));
		return R.data(pages);
	}

	/**
	 * 自定义分页 声聊记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入voiceChatRecord")
	public R<IPage<VoiceChatRecordVO>> page(VoiceChatRecordSearchDTO voiceChatRecord, Query query) {
		IPage<VoiceChatRecordVO> pages = voiceChatRecordService.selectVoiceChatRecordPage(Condition.getPage(query), voiceChatRecord);
		return R.data(pages);
	}

	/**
	 * 新增 声聊记录
	 */
    @ApiLog("新增 声聊记录")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入voiceChatRecord")
	public R save(@Valid @RequestBody VoiceChatRecord voiceChatRecord) {
		return R.status(voiceChatRecordService.save(voiceChatRecord));
	}

	/**
	 * 修改 声聊记录
	 */
    @ApiLog("修改 声聊记录")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入voiceChatRecord")
	public R update(@Valid @RequestBody VoiceChatRecord voiceChatRecord) {
		return R.status(voiceChatRecordService.updateById(voiceChatRecord));
	}

	/**
	 * 新增或修改 声聊记录
	 */
    @ApiLog("新增或修改 声聊记录")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入voiceChatRecord")
	public R submit(@Valid @RequestBody VoiceChatRecord voiceChatRecord) {
		return R.status(voiceChatRecordService.saveOrUpdate(voiceChatRecord));
	}


	/**
	 * 删除 声聊记录
	 */
    @ApiLog("删除 声聊记录")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(voiceChatRecordService.removeByIds(Func.toLongList(ids)));
	}


	@GetMapping("/export")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "导出声聊记录", notes = "传入liveRoomRecord")
	public void export(VoiceChatRecordSearchDTO voiceChatRecord, HttpServletResponse response) {
		List<VoiceChatRecordExcelVo> list = voiceChatRecordService.exportVoiceChatRecord(voiceChatRecord);
		ExcelUtil.export(response, "聲聊記錄" + DateUtil.time(), "聲聊記錄", list, VoiceChatRecordExcelVo.class);
	}


}
