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
package org.springblade.operation.controller;

import com.google.common.collect.Maps;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.common.utils.Result;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.im.operation.entity.Version;
import org.springblade.operation.config.ApplicationConfig;
import org.springblade.operation.service.VersionService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Objects;

/**
 * App版本 控制器
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Controller
@AllArgsConstructor
@RequestMapping("/version")
@Api(value = "App版本", tags = "App版本接口")
public class VersionController extends BladeController {

	private final VersionService versionService;

	private ApplicationConfig applicationConfig;

	/**
	 * 功能隐藏
	 *
	 * @author Tyd
	 * @date 2020-08-13 9:59
	 */
	@ApiOperation("功能隐藏")
	@GetMapping("/hide")
	@ResponseBody
	public Result hide(@RequestParam String version, @RequestParam(defaultValue = "1") Integer device) {
		return versionService.hide(version, device);
	}

	@RequestMapping(value = "/getVersion", method = {RequestMethod.GET, RequestMethod.POST})
	@ResponseBody
	public Result getVersion(@RequestParam(defaultValue = "1") int device,
							 @RequestParam(defaultValue = "0.0.1") String curversion) {
		return versionService.getUpdateVersion(curversion, device);
	}

	/**
	 * 打开pg下载页
	 *
	 * @author Tyd
	 * @date 2020/4/13 16:18
	 */
	@GetMapping("/download/index")
	public String download() {
		return "pgTalkDownload";
	}

	@ApiOperation("获取金砖下载地址")
	@ResponseBody
	@GetMapping("/getjzDownload")
	public Result<String> getjzDownload() {
		String downloadUrl = applicationConfig.getJzDownload();
		return Result.createSuccessData(downloadUrl);
	}

	@ApiOperation("PG下载地址")
	@RequestMapping(value = "/pgDownloadUrl", method = {RequestMethod.GET, RequestMethod.POST})
	@ResponseBody
	public Result<String> downloadUrl() {
		return Result.createSuccessData(applicationConfig.getPgDownload());
	}

	@ApiOperation("app包下载地址")
	@RequestMapping(value = "/installPgTalkPackage", method = {RequestMethod.GET, RequestMethod.POST})
	@ResponseBody
	public Result<Map<String, String>> installPgTalkPackage() {
		Version android = versionService.getVersion(1);
		Version ios = versionService.getVersion(2);
		Version google = versionService.getVersion(3);
		String androidUrl = Objects.isNull(android) ? "" : android.getUrl();
		String iosUrl = Objects.isNull(ios) ? "" : ios.getUrl();
		String googleUrl = Objects.isNull(google) ? "" : google.getUrl();
		Map<String, String> result = Maps.newHashMap();
		result.put("androidUrl", androidUrl);
		result.put("iosUrl", iosUrl);
		result.put("googleUrl", googleUrl);
		return Result.createSuccessData(result);
	}

}
