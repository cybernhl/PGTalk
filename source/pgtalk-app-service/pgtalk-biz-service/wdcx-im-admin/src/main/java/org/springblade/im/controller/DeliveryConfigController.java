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
import org.springblade.common.constant.RedisKeyConstant;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.DeliveryConfigExcelVo;
import org.springblade.im.service.IDeliveryConfigService;
import org.springblade.im.third.entity.DeliveryConfig;
import org.springblade.im.third.vo.DeliveryConfigVO;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 外送服务配置 控制器
 *
 * @author BladeX
 * @since 2021-09-22
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/deliveryconfig")
@Api(value = "外送服务配置", tags = "外送服务配置接口")
public class DeliveryConfigController extends BladeController {

	private final IDeliveryConfigService deliveryConfigService;

	private final BladeStringRedis bladeStringRedis;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入deliveryConfig")
	public R<DeliveryConfig> detail(DeliveryConfig deliveryConfig) {
		DeliveryConfig detail = deliveryConfigService.getOne(Condition.getQueryWrapper(deliveryConfig));
		return R.data(detail);
	}

	/**
	 * 分页 外送服务配置
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入deliveryConfig")
	public R<IPage<DeliveryConfig>> list(DeliveryConfig deliveryConfig, Query query) {
		IPage<DeliveryConfig> pages = deliveryConfigService.page(Condition.getPage(query), Condition.getQueryWrapper(deliveryConfig));
		return R.data(pages);
	}

	/**
	 * 自定义分页 外送服务配置
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入deliveryConfig")
	public R<IPage<DeliveryConfigVO>> page(DeliveryConfigVO deliveryConfig, Query query) {
		IPage<DeliveryConfigVO> pages = deliveryConfigService.selectDeliveryConfigPage(Condition.getPage(query), deliveryConfig);
		return R.data(pages);
	}

	/**
	 * 新增 外送服务配置
	 */
    @ApiLog("新增 外送服务配置")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入deliveryConfig")
	public R save(@Valid @RequestBody DeliveryConfig deliveryConfig) {
		return R.status(deliveryConfigService.save(deliveryConfig));
	}

	/**
	 * 修改 外送服务配置
	 */
    @ApiLog("修改 外送服务配置")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入deliveryConfig")
	public R update(@Valid @RequestBody DeliveryConfig deliveryConfig) {
		return R.status(deliveryConfigService.updateById(deliveryConfig));
	}

	/**
	 * 新增或修改 外送服务配置
	 */
    @ApiLog("新增或修改 外送服务配置")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入deliveryConfig")
	public R submit(@Valid @RequestBody DeliveryConfig deliveryConfig) {
		return R.status(deliveryConfigService.saveOrUpdate(deliveryConfig));
	}


	/**
	 * 删除 外送服务配置
	 */
    @ApiLog("删除 外送服务配置")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(deliveryConfigService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 外送服务配置
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入deliveryConfig")
    public void export(DeliveryConfig deliveryConfig, HttpServletResponse response) {
        List<DeliveryConfigExcelVo> list = deliveryConfigService.exportDeliveryConfig(deliveryConfig);
        ExcelUtil.export(response, "外送服务配置" + DateUtil.time(), "外送服务配置", list, DeliveryConfigExcelVo.class);
    }

	@GetMapping("/deliveryBailBalance")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "外送保證金")
	public R<String> getDeliveryBailBalance() {
		return R.data(bladeStringRedis.get(RedisKeyConstant.DELIVERY_BAIL_BALANCE));
	}
}
