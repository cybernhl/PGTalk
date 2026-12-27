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
import lombok.AllArgsConstructor;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.utils.Result;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.live.service.ILiveRegulationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 控制器
 *
 * @author BladeX
 * @since 2021-06-24
 */
@RestController
@AllArgsConstructor
@RequestMapping("/live-regulation")
@Api(value = "", tags = "直播服务条款")
public class LiveRegulationController extends BladeController {

	private final ILiveRegulationService liveRegulationService;

	@ApiOperation("同意服务条款")
	@PostMapping("agreeRegulation")
	public Result<String> agreeRegulation(@ApiIgnore @LoginUser Long loginUserId) {
		boolean agree = liveRegulationService.isAgree(loginUserId);
		if (agree) {
			return Result.success(TipConstant.SUCCESS);
		}
		boolean success = liveRegulationService.saveRegulation(loginUserId);
		if (success) {
			return Result.success(TipConstant.SUCCESS);
		}
		return Result.error(TipConstant.ERROR);
	}

	@ApiOperation("是否已经同意服务条款")
	@GetMapping("getIsAgree")
	public Result<Boolean> getIsAgree(@ApiIgnore @LoginUser Long loginUserId) {
		boolean agree = liveRegulationService.isAgree(loginUserId);
		return Result.data(agree);
	}

}
