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
package org.springblade.live.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.Login;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.live.vo.VoiceChatBlackVO;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.model.dto.VoiceChatUserBlackDTO;
import org.springblade.live.service.VoiceChatBlackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * 控制器
 *
 * @author BladeX
 * @since 2021-05-18
 */
@RestController
@RequestMapping("/voicechatblack")
@Api(value = "", tags = "黑名单")
public class VoiceChatBlackController extends BladeController {

	@Autowired
	private VoiceChatBlackService voiceChatBlackService;

	/**
	 * 黑名单
	 */
	@Login
	@GetMapping("/getBlackList")
	@ApiOperation(value = "黑名单列表", notes = "传入voiceChatBlack")
	public Result<List<VoiceChatBlackVO>> getBlackList(@ApiIgnore @LoginUser Long loginUserId, PageDTO pageDTO) {
		List<VoiceChatBlackVO> list = voiceChatBlackService.getBlackList(loginUserId, pageDTO);
		return Result.createSuccessData(list);
	}

	/**
	 * 添加黑名单
	 */
	@Login
	@PostMapping("/submit")
	@ApiOperation(value = "设置黑名单", notes = "添加黑名单")
	public Result submit(@ApiIgnore @LoginUser Long loginUserId, @RequestBody VoiceChatUserBlackDTO voiceChatUserBlackDTO) {
		boolean success = voiceChatBlackService.submit(loginUserId,voiceChatUserBlackDTO.getVoiceUserId());
		if (success) {
			return Result.createSimpleSuccess(TipConstant.SUCCESS);
		}
		return Result.createFail(TipConstant.ERROR);
	}

	/**
	 * 删除
	 */
	@Login
	@PostMapping("/remove")
	@ApiOperation(value = "删除", notes = "移除黑名单")
	public Result remove(@ApiIgnore @LoginUser Long loginUserId, @RequestBody VoiceChatUserBlackDTO voiceChatUserBlackDTO) {
		boolean success = voiceChatBlackService.removeBlack(loginUserId, voiceChatUserBlackDTO.getVoiceUserId());
		if (success) {
			return Result.createSimpleSuccess(TipConstant.SUCCESS);
		}
		return Result.createFail(TipConstant.ERROR);
	}
}
