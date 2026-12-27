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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
import org.springblade.im.operation.dto.ServiceAutoReplyConfigDTO;
import org.springblade.im.operation.entity.ServiceAutoReplyConfig;
import org.springblade.im.service.IServiceAutoReplyConfigService;
import org.springblade.im.operation.vo.ServiceAutoReplyConfigVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 客服自动回复配置 控制器
 *
 * @author BladeX
 * @since 2020-08-20
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/serviceautoreplyconfig")
@Api(value = "客服自动回复配置", tags = "客服自动回复配置接口")
public class ServiceAutoReplyConfigController extends BladeController {

	private final IServiceAutoReplyConfigService serviceAutoReplyConfigService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入serviceAutoReplyConfig")
	public R<ServiceAutoReplyConfig> detail(ServiceAutoReplyConfig serviceAutoReplyConfig) {
		ServiceAutoReplyConfig detail = serviceAutoReplyConfigService.getOne(Condition.getQueryWrapper(serviceAutoReplyConfig));
		return R.data(detail);
	}

	/**
	 * 分页 客服自动回复配置
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入serviceAutoReplyConfig")
	public R<IPage<ServiceAutoReplyConfig>> list(ServiceAutoReplyConfigDTO serviceAutoReplyConfig, Query query) {
		QueryWrapper<ServiceAutoReplyConfig> queryWrapper = Condition.getQueryWrapper(serviceAutoReplyConfig);
		queryWrapper.lambda()
			.orderByDesc(ServiceAutoReplyConfig::getCreateTime)
			.between(Func.isNotEmpty(serviceAutoReplyConfig.getSearchStartTime()) && Func.isNotEmpty(serviceAutoReplyConfig.getSearchEndTime()), ServiceAutoReplyConfig::getCreateTime, serviceAutoReplyConfig.getSearchStartTime(), serviceAutoReplyConfig.getSearchEndTime());
		IPage<ServiceAutoReplyConfig> pages = serviceAutoReplyConfigService.page(Condition.getPage(query), queryWrapper);
		return R.data(pages);
	}

	/**
	 * 自定义分页 客服自动回复配置
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入serviceAutoReplyConfig")
	public R<IPage<ServiceAutoReplyConfigVO>> page(ServiceAutoReplyConfigVO serviceAutoReplyConfig, Query query) {
		IPage<ServiceAutoReplyConfigVO> pages = serviceAutoReplyConfigService.selectServiceAutoReplyConfigPage(Condition.getPage(query), serviceAutoReplyConfig);
		return R.data(pages);
	}

	/**
	 * 新增 客服自动回复配置
	 */
    @ApiLog("新增 客服自动回复配置")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入serviceAutoReplyConfig")
	public R save(@Valid @RequestBody ServiceAutoReplyConfig serviceAutoReplyConfig) {
		return R.status(serviceAutoReplyConfigService.save(serviceAutoReplyConfig));
	}

	/**
	 * 修改 客服自动回复配置
	 */
    @ApiLog("修改 客服自动回复配置")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入serviceAutoReplyConfig")
	public R update(@Valid @RequestBody ServiceAutoReplyConfig serviceAutoReplyConfig) {
		return R.status(serviceAutoReplyConfigService.updateById(serviceAutoReplyConfig));
	}

	/**
	 * 新增或修改 客服自动回复配置
	 */
    @ApiLog("新增或修改 客服自动回复配置")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改客服自动回复配置", notes = "传入serviceAutoReplyConfig")
	public R submit(@Valid @RequestBody ServiceAutoReplyConfig serviceAutoReplyConfig) {
		boolean flag = serviceAutoReplyConfigService.saveOrUpdate(serviceAutoReplyConfig);
		if (flag) {
			serviceAutoReplyConfigService.refreshServiceAutoReplyConfig(serviceAutoReplyConfig.getUserId());
		}
		return R.status(flag);
	}


	/**
	 * 删除 客服自动回复配置
	 */
	@ApiLog("删除 客服自动回复配置")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入id, userId")
	public R remove(@ApiParam(value = "主键", required = true) @RequestParam String id, @ApiParam(value = "用户Id", required = true) @RequestParam Long userId) {
		boolean remove = serviceAutoReplyConfigService.removeById(id);
		if (remove) {
			serviceAutoReplyConfigService.refreshServiceAutoReplyConfig(userId);
		}
		return R.status(remove);
	}
}
