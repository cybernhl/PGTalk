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
import org.springblade.im.third.dto.UserPayOrdersDTO;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.third.entity.UserPayOrders;
import org.springblade.im.third.vo.UserPayOrdersVO;
import org.springblade.im.service.IUserPayOrdersService;
import org.springblade.core.boot.ctrl.BladeController;

/**
 * 用户支付订单表 控制器
 *
 * @author BladeX
 * @since 2020-09-01
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/userpayorders")
@Api(value = "用户支付订单表", tags = "用户支付订单表接口")
public class UserPayOrdersController extends BladeController {

	private final IUserPayOrdersService userPayOrdersService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入userPayOrders")
	public R<UserPayOrders> detail(UserPayOrders userPayOrders) {
		UserPayOrders detail = userPayOrdersService.getOne(Condition.getQueryWrapper(userPayOrders));
		return R.data(detail);
	}

	/**
	 * 分页 用户支付订单表
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入userPayOrders")
	public R<IPage<UserPayOrders>> list(UserPayOrders userPayOrders, Query query) {
		IPage<UserPayOrders> pages = userPayOrdersService.page(Condition.getPage(query), Condition.getQueryWrapper(userPayOrders));
		return R.data(pages);
	}

	/**
	 * 自定义分页 用户支付订单表
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "用户支付订单列表", notes = "传入userPayOrders")
	public R<IPage<UserPayOrdersVO>> page(UserPayOrdersDTO userPayOrders, Query query) {
		IPage<UserPayOrdersVO> pages = userPayOrdersService.selectUserPayOrdersPage(Condition.getPage(query), userPayOrders);
		return R.data(pages);
	}

	/**
	 * 新增 用户支付订单表
	 */
    @ApiLog("新增 用户支付订单表")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入userPayOrders")
	public R save(@Valid @RequestBody UserPayOrders userPayOrders) {
		return R.status(userPayOrdersService.save(userPayOrders));
	}

	/**
	 * 修改 用户支付订单表
	 */
    @ApiLog("修改 用户支付订单表")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入userPayOrders")
	public R update(@Valid @RequestBody UserPayOrders userPayOrders) {
		return R.status(userPayOrdersService.updateById(userPayOrders));
	}

	/**
	 * 新增或修改 用户支付订单表
	 */
    @ApiLog("新增或修改 用户支付订单表")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入userPayOrders")
	public R submit(@Valid @RequestBody UserPayOrders userPayOrders) {
		return R.status(userPayOrdersService.saveOrUpdate(userPayOrders));
	}


	/**
	 * 删除 用户支付订单表
	 */
    @ApiLog("删除 用户支付订单表")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(userPayOrdersService.removeByIds(Func.toLongList(ids)));
	}


}
