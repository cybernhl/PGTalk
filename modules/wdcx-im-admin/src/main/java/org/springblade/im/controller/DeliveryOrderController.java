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
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.DeliveryOrderExcelVo;
import org.springblade.im.service.IDeliveryOrderService;
import org.springblade.im.third.entity.DeliveryOrder;
import org.springblade.im.third.vo.DeliveryOrderVO;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 外送订单 控制器
 *
 * @author BladeX
 * @since 2021-09-17
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/deliveryorder")
@Api(value = "外送订单", tags = "外送订单接口")
public class DeliveryOrderController extends BladeController {

	private final IDeliveryOrderService deliveryOrderService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入deliveryOrder")
	public R<DeliveryOrder> detail(DeliveryOrder deliveryOrder) {
		DeliveryOrder detail = deliveryOrderService.getOne(Condition.getQueryWrapper(deliveryOrder));
		return R.data(detail);
	}

	/**
	 * 分页 外送订单
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "外送订单列表", notes = "传入deliveryOrder")
	public R<IPage<DeliveryOrder>> list(@ApiIgnore @RequestParam Map<String, Object> deliveryOrder, Query query) {
		IPage<DeliveryOrder> pages = deliveryOrderService.page(Condition.getPage(query), Condition.getQueryWrapper(deliveryOrder, DeliveryOrder.class).lambda().orderByDesc(DeliveryOrder::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 外送订单
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入deliveryOrder")
	public R<IPage<DeliveryOrderVO>> page(DeliveryOrderVO deliveryOrder, Query query) {
		IPage<DeliveryOrderVO> pages = deliveryOrderService.selectDeliveryOrderPage(Condition.getPage(query), deliveryOrder);
		return R.data(pages);
	}

	/**
	 * 新增 外送订单
	 */
    @ApiLog("新增 外送订单")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入deliveryOrder")
	public R save(@Valid @RequestBody DeliveryOrder deliveryOrder) {
		return R.status(deliveryOrderService.save(deliveryOrder));
	}

	/**
	 * 修改 外送订单
	 */
    @ApiLog("修改 外送订单")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入deliveryOrder")
	public R update(@Valid @RequestBody DeliveryOrder deliveryOrder) {
		return R.status(deliveryOrderService.updateById(deliveryOrder));
	}

	/**
	 * 新增或修改 外送订单
	 */
    @ApiLog("新增或修改 外送订单")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入deliveryOrder")
	public R submit(@Valid @RequestBody DeliveryOrder deliveryOrder) {
		return R.status(deliveryOrderService.saveOrUpdate(deliveryOrder));
	}


	/**
	 * 删除 外送订单
	 */
    @ApiLog("删除 外送订单")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(deliveryOrderService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 外送订单
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入deliveryOrder")
    public void export(DeliveryOrder deliveryOrder, HttpServletResponse response) {
        List<DeliveryOrderExcelVo> list = deliveryOrderService.exportDeliveryOrder(deliveryOrder);
        ExcelUtil.export(response, "外送订单" + DateUtil.time(), "外送订单", list, DeliveryOrderExcelVo.class);
    }

}
