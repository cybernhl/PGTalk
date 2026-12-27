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
import org.springblade.im.excel.StoreProductCategoryExcelVo;
import org.springblade.im.operation.dto.StoreProductCategoryDTO;
import org.springblade.im.operation.entity.StoreProductCategory;
import org.springblade.im.operation.vo.StoreProductCategoryVO;
import org.springblade.im.service.IStoreProductCategoryService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 商城商品類目管理 控制器
 *
 * @author BladeX
 * @since 2022-11-10
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/storeproductcategory")
@Api(value = "商城商品類目管理", tags = "商城商品類目管理接口")
public class StoreProductCategoryController extends BladeController {

	private final IStoreProductCategoryService storeProductCategoryService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入storeProductCategory")
	public R<StoreProductCategoryVO> detail(StoreProductCategory storeProductCategory) {
		return R.data(storeProductCategoryService.detail(storeProductCategory));
	}

	/**
	 * 分页 商城商品類目管理
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "商城商品類目管理", notes = "传入storeProductCategory")
	public R<IPage<StoreProductCategory>> list(@RequestParam Map<String, Object> storeProductCategory, Query query) {
		IPage<StoreProductCategory> pages = storeProductCategoryService.page(Condition.getPage(query), Condition.getQueryWrapper(storeProductCategory, StoreProductCategory.class).lambda().orderByAsc(StoreProductCategory::getSort));
		return R.data(pages);
	}

	/**
	 * 自定义分页 商城商品類目管理
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入storeProductCategory")
	public R<IPage<StoreProductCategoryVO>> page(StoreProductCategoryVO storeProductCategory, Query query) {
		IPage<StoreProductCategoryVO> pages = storeProductCategoryService.selectStoreProductCategoryPage(Condition.getPage(query), storeProductCategory);
		return R.data(pages);
	}

	/**
	 * 新增 商城商品類目管理
	 */
    @ApiLog("新增 商城商品類目管理")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入storeProductCategory")
	public R save(@Valid @RequestBody StoreProductCategory storeProductCategory) {
		return R.status(storeProductCategoryService.save(storeProductCategory));
	}

	/**
	 * 修改 商城商品類目管理
	 */
	@Caching(evict = {
		@CacheEvict(cacheNames = "StoreProductCategoryListCache", allEntries = true, condition = "#storeProductCategory.bizType == 1"),
		@CacheEvict(cacheNames = "HotStoreProductCategoryListCache", allEntries = true, condition = "#storeProductCategory.bizType == 0")
	})
	@ApiLog("修改 商城商品類目管理")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入storeProductCategory")
	public R update(@Valid @RequestBody StoreProductCategory storeProductCategory) {
		return R.status(storeProductCategoryService.updateById(storeProductCategory));
	}

	/**
	 * 新增或修改 商城商品類目管理
	 */
	@Caching(evict = {
		@CacheEvict(cacheNames = "StoreProductCategoryListCache", allEntries = true, condition = "#storeProductCategory.bizType == 1 && #result.code == 200"),
		@CacheEvict(cacheNames = "HotStoreProductCategoryListCache", allEntries = true, condition = "#storeProductCategory.bizType == 0 && #result.code == 200")
	})
	@ApiLog("新增或修改 商城商品類目管理")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入storeProductCategory")
	public R submit(@Valid @RequestBody StoreProductCategoryDTO storeProductCategory) {
		return R.status(storeProductCategoryService.submitStoreProductCategory(storeProductCategory));
	}


	/**
	 * 删除 商城商品類目管理
	 */
    @ApiLog("删除 商城商品類目管理")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(storeProductCategoryService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 商城商品類目管理
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入storeProductCategory")
    public void export(StoreProductCategory storeProductCategory, HttpServletResponse response) {
        List<StoreProductCategoryExcelVo> list = storeProductCategoryService.exportStoreProductCategory(storeProductCategory);
        ExcelUtil.export(response, "商城商品類目管理" + DateUtil.time(), "商城商品類目管理", list, StoreProductCategoryExcelVo.class);
    }

}
