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
import org.springblade.im.excel.IndexQuickFeaturesExcelVo;
import org.springblade.im.operation.entity.IndexQuickFeatures;
import org.springblade.im.operation.vo.IndexQuickFeaturesVO;
import org.springblade.im.service.IIndexQuickFeaturesService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 首頁快捷功能 控制器
 *
 * @author BladeX
 * @since 2021-12-20
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/indexquickfeatures")
@Api(value = "首頁快捷功能", tags = "首頁快捷功能接口")
public class IndexQuickFeaturesController extends BladeController {

	private final IIndexQuickFeaturesService indexQuickFeaturesService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入indexQuickFeatures")
	public R<IndexQuickFeatures> detail(IndexQuickFeatures indexQuickFeatures) {
		IndexQuickFeatures detail = indexQuickFeaturesService.getOne(Condition.getQueryWrapper(indexQuickFeatures));
		return R.data(detail);
	}

	/**
	 * 分页 首頁快捷功能
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "快捷功能", notes = "传入indexQuickFeatures")
	public R<IPage<IndexQuickFeatures>> list(IndexQuickFeatures indexQuickFeatures, Query query) {
		IPage<IndexQuickFeatures> pages = indexQuickFeaturesService.page(Condition.getPage(query), Condition.getQueryWrapper(indexQuickFeatures).lambda().orderByAsc(IndexQuickFeatures::getSort).orderByDesc(IndexQuickFeatures::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 首頁快捷功能
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入indexQuickFeatures")
	public R<IPage<IndexQuickFeaturesVO>> page(IndexQuickFeaturesVO indexQuickFeatures, Query query) {
		IPage<IndexQuickFeaturesVO> pages = indexQuickFeaturesService.selectIndexQuickFeaturesPage(Condition.getPage(query), indexQuickFeatures);
		return R.data(pages);
	}

	/**
	 * 新增 首頁快捷功能
	 */
	@Caching(evict = {
		@CacheEvict(cacheNames = "IndexModuleCache", key = "'quick_features'"),
		@CacheEvict(cacheNames = "IndexModuleCache", key = "'all_quick_features'")
	})
	@ApiLog("新增 首頁快捷功能")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入indexQuickFeatures")
	public R save(@Valid @RequestBody IndexQuickFeatures indexQuickFeatures) {
		return R.status(indexQuickFeaturesService.save(indexQuickFeatures));
	}

	/**
	 * 修改 首頁快捷功能
	 */
	@Caching(evict = {
		@CacheEvict(cacheNames = "IndexModuleCache", key = "'quick_features'"),
		@CacheEvict(cacheNames = "IndexModuleCache", key = "'all_quick_features'")
	})
	@ApiLog("修改 首頁快捷功能")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入indexQuickFeatures")
	public R update(@Valid @RequestBody IndexQuickFeatures indexQuickFeatures) {
		return R.status(indexQuickFeaturesService.updateById(indexQuickFeatures));
	}

	/**
	 * 新增或修改 首頁快捷功能
	 */

	@Caching(evict = {
		@CacheEvict(cacheNames = "IndexModuleCache", key = "'quick_features'"),
		@CacheEvict(cacheNames = "IndexModuleCache", key = "'all_quick_features'")
	})
	@ApiLog("新增或修改 首頁快捷功能")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入indexQuickFeatures")
	public R submit(@Valid @RequestBody IndexQuickFeatures indexQuickFeatures) {
		return R.status(indexQuickFeaturesService.saveOrUpdate(indexQuickFeatures));
	}


	/**
	 * 删除 首頁快捷功能
	 */
	@ApiLog("删除 首頁快捷功能")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(indexQuickFeaturesService.removeByIds(Func.toLongList(ids)));
	}


	/**
	 * 导出 首頁快捷功能
	 */
	@GetMapping("/export")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "导出", notes = "传入indexQuickFeatures")
	public void export(IndexQuickFeatures indexQuickFeatures, HttpServletResponse response) {
		List<IndexQuickFeaturesExcelVo> list = indexQuickFeaturesService.exportIndexQuickFeatures(indexQuickFeatures);
		ExcelUtil.export(response, "首頁快捷功能" + DateUtil.time(), "首頁快捷功能", list, IndexQuickFeaturesExcelVo.class);
	}

}
