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

import io.swagger.annotations.*;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import lombok.AllArgsConstructor;
import javax.validation.Valid;

import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.third.entity.Application;
import org.springblade.im.third.vo.ApplicationVO;
import org.springblade.im.service.IApplicationService;
import org.springblade.core.boot.ctrl.BladeController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.Map;

/**
 * 应用程序 控制器
 *
 * @author BladeX
 * @since 2020-12-25
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/application")
@Api(value = "应用程序", tags = "应用程序接口")
public class ApplicationController extends BladeController {

	private final IApplicationService applicationService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入application")
	public R<Application> detail(Application application) {
		Application detail = applicationService.getOne(Condition.getQueryWrapper(application));
		return R.data(detail);
	}

	/**
	 * 分页 应用程序
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "应用程序列表", notes = "传入application")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "name", value = "名字", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status_equal", value = "状态", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
	})
	public R<IPage<Application>> list(@ApiIgnore @RequestParam Map<String, Object> application, Query query) {
		IPage<Application> pages = applicationService.page(Condition.getPage(query),
			Condition.getQueryWrapper(application, Application.class)
				.lambda()
				.orderByAsc(Application::getSort)
				.orderByAsc(Application::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 应用程序
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入application")
	public R<IPage<ApplicationVO>> page(ApplicationVO application, Query query) {
		IPage<ApplicationVO> pages = applicationService.selectApplicationPage(Condition.getPage(query), application);
		return R.data(pages);
	}

	/**
	 * 新增 应用程序
	 */
    @ApiLog("新增 应用程序")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入application")
	public R save(@Valid @RequestBody Application application) {
		return R.status(applicationService.save(application));
	}

	/**
	 * 修改 应用程序
	 */
    @ApiLog("修改 应用程序")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入application")
	public R update(@Valid @RequestBody Application application) {
		application.setOperator(AuthUtil.getUserName());
		return R.status(applicationService.updateById(application));
	}

	/**
	 * 新增或修改 应用程序
	 */
    @ApiLog("新增或修改 应用程序")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入application")
	public R submit(@Valid @RequestBody Application application) {
		application.setOperator(AuthUtil.getUserName());
		return R.status(applicationService.saveOrUpdate(application));
	}


	/**
	 * 删除 应用程序
	 */
    @ApiLog("删除 应用程序")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(applicationService.removeByIds(Func.toLongList(ids)));
	}

	/**
	 * 应用程序入口配置
	 */
	@PostMapping("/main")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "应用程序入口配置")
	public R main() {
		return applicationService.applicationEnableList();
	}

	/**
	 * 修改 应用程序入口配置
	 */
	@ApiLog("修改应用程序入口配置")
	@PostMapping("/updateEnable")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "修改应用程序入口配置")
	public R main(String key, String value) {
		return applicationService.updateApplicationEnable(key, value);
	}
}
