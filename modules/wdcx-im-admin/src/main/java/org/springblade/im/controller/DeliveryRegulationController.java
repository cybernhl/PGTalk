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
import javax.validation.Valid;

import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.im.excel.DeliveryRegulationExcelVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.third.entity.DeliveryRegulation;
import org.springblade.im.third.vo.DeliveryRegulationVO;
import org.springblade.im.service.IDeliveryRegulationService;
import org.springblade.core.boot.ctrl.BladeController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 *  控制器
 *
 * @author BladeX
 * @since 2021-10-12
 */
@RestController
@AllArgsConstructor
@RequestMapping("/deliveryregulation")
@Api(value = "", tags = "接口")
public class DeliveryRegulationController extends BladeController {

	private final IDeliveryRegulationService deliveryRegulationService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入deliveryRegulation")
	public R<DeliveryRegulation> detail(DeliveryRegulation deliveryRegulation) {
		DeliveryRegulation detail = deliveryRegulationService.getOne(Condition.getQueryWrapper(deliveryRegulation));
		return R.data(detail);
	}

	/**
	 * 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入deliveryRegulation")
	public R<IPage<DeliveryRegulation>> list(DeliveryRegulation deliveryRegulation, Query query) {
		IPage<DeliveryRegulation> pages = deliveryRegulationService.page(Condition.getPage(query), Condition.getQueryWrapper(deliveryRegulation));
		return R.data(pages);
	}

	/**
	 * 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入deliveryRegulation")
	public R<IPage<DeliveryRegulationVO>> page(DeliveryRegulationVO deliveryRegulation, Query query) {
		IPage<DeliveryRegulationVO> pages = deliveryRegulationService.selectDeliveryRegulationPage(Condition.getPage(query), deliveryRegulation);
		return R.data(pages);
	}

	/**
	 * 新增
	 */
    @ApiLog("新增 ")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入deliveryRegulation")
	public R save(@Valid @RequestBody DeliveryRegulation deliveryRegulation) {
		return R.status(deliveryRegulationService.save(deliveryRegulation));
	}

	/**
	 * 修改
	 */
    @ApiLog("修改 ")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入deliveryRegulation")
	public R update(@Valid @RequestBody DeliveryRegulation deliveryRegulation) {
		return R.status(deliveryRegulationService.updateById(deliveryRegulation));
	}

	/**
	 * 新增或修改
	 */
    @ApiLog("新增或修改 ")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入deliveryRegulation")
	public R submit(@Valid @RequestBody DeliveryRegulation deliveryRegulation) {
		return R.status(deliveryRegulationService.saveOrUpdate(deliveryRegulation));
	}


	/**
	 * 删除
	 */
    @ApiLog("删除 ")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(deliveryRegulationService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入deliveryRegulation")
    public void export(DeliveryRegulation deliveryRegulation, HttpServletResponse response) {
        List<DeliveryRegulationExcelVo> list = deliveryRegulationService.exportDeliveryRegulation(deliveryRegulation);
        ExcelUtil.export(response, "" + DateUtil.time(), "", list, DeliveryRegulationExcelVo.class);
    }

}
