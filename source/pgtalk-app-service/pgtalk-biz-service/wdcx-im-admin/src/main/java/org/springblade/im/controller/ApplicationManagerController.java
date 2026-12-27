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
import org.apache.commons.lang.StringUtils;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.RoleConstant;
import org.springblade.core.tool.utils.AesUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.third.cache.ThirdManagerCache;
import org.springblade.im.third.entity.ApplicationManager;
import org.springblade.im.service.IApplicationManagerService;
import org.springblade.im.third.vo.ApplicationManagerVO;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 应用管理 控制器
 *
 * @author BladeX
 * @since 2020-09-01
 */
@RestController
@AllArgsConstructor
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
@RequestMapping("/imAdmin/applicationmanager")
@Api(value = "应用管理", tags = "应用管理接口")
public class ApplicationManagerController extends BladeController {

	private final IApplicationManagerService applicationManagerService;

	private StringRedisTemplate stringRedisTemplate;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入applicationManager")
	public R<ApplicationManager> detail(ApplicationManager applicationManager) {
		ApplicationManager detail = applicationManagerService.getOne(Condition.getQueryWrapper(applicationManager));
		return R.data(detail);
	}

	/**
	 * 分页 应用管理
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入applicationManager")
	public R<IPage<ApplicationManager>> list(ApplicationManager applicationManager, Query query) {
		IPage<ApplicationManager> pages = applicationManagerService.page(Condition.getPage(query), Condition.getQueryWrapper(applicationManager));
		return R.data(pages);
	}

	/**
	 * 自定义分页 应用管理
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入applicationManager")
	public R<IPage<ApplicationManagerVO>> page(ApplicationManagerVO applicationManager, Query query) {
		IPage<ApplicationManagerVO> pages = applicationManagerService.selectApplicationManagerPage(Condition.getPage(query), applicationManager);
		return R.data(pages);
	}

	/**
	 * 新增 应用管理
	 */
    @ApiLog("生成应用秘钥")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "生成应用秘钥", notes = "传入name")
	public R save(@Valid @RequestBody ApplicationManager applicationManager) {
		String dataKey = AesUtil.genAesKey();
		String secretKey = AesUtil.genAesKey();
		String appId = StringUtils.substring(AesUtil.genAesKey(), 14);
		applicationManager.setAppId(appId.toUpperCase());
		applicationManager.setSecretKey(secretKey.toUpperCase());
		applicationManager.setDataKey(dataKey.toUpperCase());
//		stringRedisTemplate.opsForHash().put("ApplicationDomain", appId, applicationManager.getDomain());
		return R.status(applicationManagerService.save(applicationManager));
	}

	/**
	 * 修改 应用管理
	 */
    @ApiLog("修改 应用管理")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入applicationManager")
	public R update(@Valid @RequestBody ApplicationManager applicationManager) {
		return R.status(applicationManagerService.updateById(applicationManager));
	}

	/**
	 * 新增或修改 应用管理
	 */
    @ApiLog("新增或修改 应用管理")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入applicationManager")
	public R submit(@Valid @RequestBody ApplicationManager applicationManager) {
//		stringRedisTemplate.opsForHash().put("ApplicationDomain", applicationManager.getAppId(), applicationManager.getDomain());
		ThirdManagerCache.cleanCacheApplication(applicationManager.getAppId());
		return R.status(applicationManagerService.saveOrUpdate(applicationManager));
	}


	/**
	 * 删除 应用管理
	 */
    @ApiLog("删除 应用管理")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(applicationManagerService.removeByIds(Func.toLongList(ids)));
	}


}
