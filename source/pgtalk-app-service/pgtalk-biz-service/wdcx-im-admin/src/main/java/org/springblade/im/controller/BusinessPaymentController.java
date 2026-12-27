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
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.user.entity.BusinessPayment;
import org.springblade.im.service.IBusinessPaymentService;
import org.springblade.im.service.IBusinessService;
import org.springblade.im.user.vo.BusinessPaymentVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 商家收款方式 控制器
 *
 * @author BladeX
 * @since 2020-05-19
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/businesspayment")
@Api(value = "商家收款方式", tags = "商家收款方式接口")
public class BusinessPaymentController extends BladeController {

	private IBusinessPaymentService businessPaymentService;

	private IBusinessService businessService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入businessPayment")
	public R<BusinessPayment> detail(BusinessPayment businessPayment) {
		BusinessPayment detail = businessPaymentService.getOne(Condition.getQueryWrapper(businessPayment));
		return R.data(detail);
	}

	/**
	 * 分页 商家收款方式
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入businessPayment")
	public R<IPage<BusinessPayment>> list(BusinessPayment businessPayment, Query query) {
		IPage<BusinessPayment> pages = businessPaymentService.page(Condition.getPage(query), Condition.getQueryWrapper(businessPayment));
		return R.data(pages);
	}

	/**
	 * 自定义分页 商家收款方式
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入businessPayment")
	public R<IPage<BusinessPaymentVO>> page(BusinessPaymentVO businessPayment, Query query) {
		IPage<BusinessPaymentVO> pages = businessPaymentService.selectBusinessPaymentPage(Condition.getPage(query), businessPayment);
		return R.data(pages);
	}

	/**
	 * 新增 商家收款方式
	 */
	@ApiLog("新增 商家收款方式")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入businessPayment")
	public R save(@Valid @RequestBody BusinessPayment businessPayment) {
		return R.status(businessPaymentService.save(businessPayment));
	}

	/**
	 * 修改 商家收款方式
	 */
	@ApiLog("修改 商家收款方式")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入businessPayment")
	public R update(@Valid @RequestBody BusinessPayment businessPayment) {
		return R.status(businessPaymentService.updateById(businessPayment));
	}

	/**
	 * 新增或修改 商家收款方式
	 */
	@ApiLog("新增或修改 商家收款方式")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入businessPayment")
	public R submit(@Valid @RequestBody BusinessPayment businessPayment) {
		return R.status(businessPaymentService.saveOrUpdate(businessPayment));
	}


	/**
	 * 删除 商家收款方式
	 */
	@ApiLog("删除 商家收款方式")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(businessPaymentService.removeByIds(Func.toLongList(ids)));
	}
}
