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
import org.springblade.im.excel.StoreProductExcelVo;
import org.springblade.im.operation.entity.StoreProduct;
import org.springblade.im.operation.vo.StoreProductVO;
import org.springblade.im.service.IStoreProductService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 商城商品管理 控制器
 *
 * @author BladeX
 * @since 2022-11-10
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/storeproduct")
@Api(value = "商城商品管理", tags = "商城商品管理接口")
public class StoreProductController extends BladeController {

	private final IStoreProductService storeProductService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入storeProduct")
	public R<StoreProduct> detail(StoreProduct storeProduct) {
		StoreProduct detail = storeProductService.getOne(Condition.getQueryWrapper(storeProduct));
		return R.data(detail);
	}

	/**
	 * 分页 商城商品管理
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入storeProduct")
	public R<IPage<StoreProduct>> list(StoreProduct storeProduct, Query query) {
		IPage<StoreProduct> pages = storeProductService.page(Condition.getPage(query), Condition.getQueryWrapper(storeProduct));
		return R.data(pages);
	}

	/**
	 * 自定义分页 商城商品管理
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入storeProduct")
	public R<IPage<StoreProductVO>> page(StoreProductVO storeProduct, Query query) {
		IPage<StoreProductVO> pages = storeProductService.selectStoreProductPage(Condition.getPage(query), storeProduct);
		return R.data(pages);
	}

	/**
	 * 新增 商城商品管理
	 */
    @ApiLog("新增 商城商品管理")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入storeProduct")
	public R save(@Valid @RequestBody StoreProduct storeProduct) {
		return R.status(storeProductService.save(storeProduct));
	}

	/**
	 * 修改 商城商品管理
	 */
    @ApiLog("修改 商城商品管理")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入storeProduct")
	public R update(@Valid @RequestBody StoreProduct storeProduct) {
		return R.status(storeProductService.updateById(storeProduct));
	}

	/**
	 * 新增或修改 商城商品管理
	 */
    @ApiLog("新增或修改 商城商品管理")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入storeProduct")
	public R submit(@Valid @RequestBody StoreProduct storeProduct) {
		return R.status(storeProductService.saveOrUpdate(storeProduct));
	}


	/**
	 * 删除 商城商品管理
	 */
    @ApiLog("删除 商城商品管理")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(storeProductService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 商城商品管理
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入storeProduct")
    public void export(StoreProduct storeProduct, HttpServletResponse response) {
        List<StoreProductExcelVo> list = storeProductService.exportStoreProduct(storeProduct);
        ExcelUtil.export(response, "商城商品管理" + DateUtil.time(), "商城商品管理", list, StoreProductExcelVo.class);
    }

}
