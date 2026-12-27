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

import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.live.entity.AppPurchaseProduct;
import org.springblade.im.live.vo.AppPurchaseProductVO;
import org.springblade.im.service.IAppPurchaseProductService;
import org.springblade.core.boot.ctrl.BladeController;

/**
 * 内购商品 控制器
 *
 * @author BladeX
 * @since 2021-05-31
 */
@RestController
@AllArgsConstructor
@RequestMapping("/apppurchaseproduct")
@Api(value = "内购商品", tags = "内购商品接口")
public class AppPurchaseProductController extends BladeController {

	private final IAppPurchaseProductService appPurchaseProductService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入appPurchaseProduct")
	public R<AppPurchaseProduct> detail(AppPurchaseProduct appPurchaseProduct) {
		AppPurchaseProduct detail = appPurchaseProductService.getOne(Condition.getQueryWrapper(appPurchaseProduct));
		return R.data(detail);
	}

	/**
	 * 分页 内购商品
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入appPurchaseProduct")
	public R<IPage<AppPurchaseProduct>> list(AppPurchaseProduct appPurchaseProduct, Query query) {
		IPage<AppPurchaseProduct> pages = appPurchaseProductService.page(Condition.getPage(query), Condition.getQueryWrapper(appPurchaseProduct));
		return R.data(pages);
	}

	/**
	 * 自定义分页 内购商品
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入appPurchaseProduct")
	public R<IPage<AppPurchaseProductVO>> page(AppPurchaseProductVO appPurchaseProduct, Query query) {
		IPage<AppPurchaseProductVO> pages = appPurchaseProductService.selectAppPurchaseProductPage(Condition.getPage(query), appPurchaseProduct);
		return R.data(pages);
	}

	/**
	 * 新增 内购商品
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入appPurchaseProduct")
	public R save(@Valid @RequestBody AppPurchaseProduct appPurchaseProduct) {
		return R.status(appPurchaseProductService.save(appPurchaseProduct));
	}

	/**
	 * 修改 内购商品
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入appPurchaseProduct")
	public R update(@Valid @RequestBody AppPurchaseProduct appPurchaseProduct) {
		return R.status(appPurchaseProductService.updateById(appPurchaseProduct));
	}

	/**
	 * 新增或修改 内购商品
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入appPurchaseProduct")
	public R submit(@Valid @RequestBody AppPurchaseProduct appPurchaseProduct) {
		return R.status(appPurchaseProductService.saveOrUpdate(appPurchaseProduct));
	}


	/**
	 * 删除 内购商品
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(appPurchaseProductService.removeByIds(Func.toLongList(ids)));
	}


}
