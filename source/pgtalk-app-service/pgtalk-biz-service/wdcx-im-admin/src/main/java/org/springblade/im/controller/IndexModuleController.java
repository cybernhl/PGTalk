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
import org.springblade.im.excel.IndexModuleExcelVo;
import org.springblade.im.operation.entity.IndexModule;
import org.springblade.im.operation.vo.IndexModuleVO;
import org.springblade.im.service.IIndexModuleService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 首頁模塊配置 控制器
 *
 * @author BladeX
 * @since 2021-12-20
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/indexmodule")
@Api(value = "首頁模塊配置", tags = "首頁模塊配置接口")
public class IndexModuleController extends BladeController {

	private final IIndexModuleService indexModuleService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入indexModule")
	public R<IndexModule> detail(IndexModule indexModule) {
		IndexModule detail = indexModuleService.getOne(Condition.getQueryWrapper(indexModule));
		return R.data(detail);
	}

	/**
	 * 分页 首頁模塊配置
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "首頁模塊", notes = "传入indexModule")
	public R<IPage<IndexModule>> list(IndexModule indexModule, Query query) {
		IPage<IndexModule> pages = indexModuleService.page(Condition.getPage(query), Condition.getQueryWrapper(indexModule));
		return R.data(pages);
	}

	/**
	 * 自定义分页 首頁模塊配置
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入indexModule")
	public R<IPage<IndexModuleVO>> page(IndexModuleVO indexModule, Query query) {
		IPage<IndexModuleVO> pages = indexModuleService.selectIndexModulePage(Condition.getPage(query), indexModule);
		return R.data(pages);
	}

	/**
	 * 新增 首頁模塊配置
	 */
	@CacheEvict(cacheNames = "IndexModuleCache", key = "#indexModule.indexType")
    @ApiLog("新增 首頁模塊配置")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入indexModule")
	public R save(@Valid @RequestBody IndexModule indexModule) {
		return R.status(indexModuleService.save(indexModule));
	}

	/**
	 * 修改 首頁模塊配置
	 */
	@CacheEvict(cacheNames = "IndexModuleCache", key = "#indexModule.indexType")
    @ApiLog("修改 首頁模塊配置")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入indexModule")
	public R update(@Valid @RequestBody IndexModule indexModule) {
		return R.status(indexModuleService.updateById(indexModule));
	}

	/**
	 * 新增或修改 首頁模塊配置
	 */
	@CacheEvict(cacheNames = "IndexModuleCache", key = "#indexModule.indexType")
    @ApiLog("新增或修改 首頁模塊配置")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入indexModule")
	public R submit(@Valid @RequestBody IndexModule indexModule) {
		return R.status(indexModuleService.saveOrUpdate(indexModule));
	}


	/**
	 * 删除 首頁模塊配置
	 */
    @ApiLog("删除 首頁模塊配置")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(indexModuleService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 首頁模塊配置
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入indexModule")
    public void export(IndexModule indexModule, HttpServletResponse response) {
        List<IndexModuleExcelVo> list = indexModuleService.exportIndexModule(indexModule);
        ExcelUtil.export(response, "首頁模塊配置" + DateUtil.time(), "首頁模塊配置", list, IndexModuleExcelVo.class);
    }

}
