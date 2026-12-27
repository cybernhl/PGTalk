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

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import lombok.AllArgsConstructor;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.DiamondPurchaseRecordExcelVo;
import org.springblade.im.model.excel.VoiceChatUserAgentExcelVo;
import org.springblade.im.model.excel.VoiceChatUserExcelVo;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.live.entity.VoiceChatUser;
import org.springblade.im.live.vo.VoiceChatUserVO;
import org.springblade.im.service.IVoiceChatUserService;
import org.springblade.core.boot.ctrl.BladeController;

import java.util.List;

/**
 * 声聊主播 控制器
 *
 * @author BladeX
 * @since 2021-03-23
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/voicechatuser")
@Api(value = "声聊主播", tags = "声聊主播接口")
public class VoiceChatUserController extends BladeController {

	private final IVoiceChatUserService voiceChatUserService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入voiceChatUser")
	public R<VoiceChatUserVO> detail(VoiceChatUserVO voiceChatUser) {
		VoiceChatUserVO detail = voiceChatUserService.selectVoiceChatUserOne(voiceChatUser);
		return R.data(detail);
	}

	/**
	 * 分页 声聊主播
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入voiceChatUser")
	public R<IPage<VoiceChatUser>> list(VoiceChatUser voiceChatUser, Query query) {
		IPage<VoiceChatUser> pages = voiceChatUserService.page(Condition.getPage(query), Condition.getQueryWrapper(voiceChatUser));
		return R.data(pages);
	}

	/**
	 * 自定义分页 声聊主播
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入voiceChatUser")
	public R<IPage<VoiceChatUserVO>> page(VoiceChatUserVO voiceChatUser, Query query) {
		IPage<VoiceChatUserVO> pages = voiceChatUserService.selectVoiceChatUserPage(Condition.getPage(query), voiceChatUser);
		return R.data(pages);
	}

	/**
	 * 新增 声聊主播
	 */
    @ApiLog("新增 声聊主播")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入voiceChatUser")
	public R save(@Valid @RequestBody VoiceChatUser voiceChatUser) {
		return R.status(voiceChatUserService.saveUser(voiceChatUser));
	}

	/**
	 * 修改 声聊主播
	 */
    @ApiLog("修改 声聊主播")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入voiceChatUser")
	public R update(@Valid @RequestBody VoiceChatUser voiceChatUser) {
		return R.status(voiceChatUserService.saveOrUpdateUser(voiceChatUser));
	}

	/**
	 * 新增或修改 声聊主播
	 */
    @ApiLog("新增或修改 声聊主播")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入voiceChatUser")
	public R submit(@Valid @RequestBody VoiceChatUser voiceChatUser) {
		return R.status(voiceChatUserService.saveOrUpdateUser(voiceChatUser));
	}


	/**
	 * 删除 声聊主播
	 */
    @ApiLog("删除 声聊主播")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(voiceChatUserService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/export")
	@ApiOperationSupport(order =4)
	@ApiOperation(value = "导出聲聊主播列表", notes = "传入walletHistory")
	public void export(VoiceChatUserVO voiceChatUserVO, HttpServletResponse response) throws Exception {
		List<VoiceChatUserExcelVo> list = voiceChatUserService.exportVoiceChatUserList(voiceChatUserVO);
		ExcelUtil.export(response, "聲聊主播" + DateUtil.time(), "聲聊主播", list, VoiceChatUserExcelVo.class);
	}

}
