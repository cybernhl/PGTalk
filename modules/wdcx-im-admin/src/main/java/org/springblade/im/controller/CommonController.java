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

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.api.R;
import org.springblade.im.model.dto.CloudFlareUploadStreamDTO;
import org.springblade.im.model.vo.CloudFlareUploadStreamResultVO;
import org.springblade.im.operation.entity.AreaInfo;
import org.springblade.im.service.IAreaInfoService;
import org.springblade.im.service.IBusinessService;
import org.springblade.im.service.impl.OssAuthTokenService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 通用 控制器
 *
 * @author BladeX
 * @since 2020-07-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("/common")
@Api(value = "通用接口", tags = "通用接口")
public class CommonController extends BladeController {

	private final IAreaInfoService areaInfoService;

	private IBusinessService businessService;

	private OssAuthTokenService ossAuthTokenService;

	/**
	 * 区号列表
	 */
	@GetMapping("/getArea")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "区号列表")
	public R<List<AreaInfo>> getArea() {
		return R.data( areaInfoService.getAreaInfoList());
	}

	/**
	 * 初始化商家权限
	 */
	@GetMapping("/initMerchantRole")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "初始化商家权限")
	public R initMerchantRole() {
		businessService.initMerchantRole();
		return R.success("成功");
	}

	@ApiOperation("獲取上傳阿里雲憑證")
	@PostMapping("/aLiYunToken")
	@ResponseBody
	public R<Map<String,Object>> aLiYunToken() {
		return ossAuthTokenService.getOssStsToken();
	}

	@ApiOperation("獲取谷歌上傳配置")
	@GetMapping("/googleStorageConfig")
	@ResponseBody
	public R<Map<String,Object>> googleStorageConfig() {
		return ossAuthTokenService.getGoogleCloudStorageConfig();
	}

	@ApiOperation("CloudFlare上傳流")
	@PostMapping("/uploadStream")
	public R<CloudFlareUploadStreamResultVO> uploadStream(@RequestBody CloudFlareUploadStreamDTO dto) {
		return R.data(ossAuthTokenService.uploadStream(dto));
	}
}
