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
import org.springblade.im.excel.BusinessInvoiceExcelVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.user.entity.BusinessInvoice;
import org.springblade.im.user.vo.BusinessInvoiceVO;
import org.springblade.im.service.IBusinessInvoiceService;
import org.springblade.core.boot.ctrl.BladeController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 商家發票信息 控制器
 *
 * @author BladeX
 * @since 2022-03-31
 */
@RestController
@AllArgsConstructor
@RequestMapping("/businessinvoice")
@Api(value = "商家發票信息", tags = "商家發票信息接口")
public class BusinessInvoiceController extends BladeController {

	private final IBusinessInvoiceService businessInvoiceService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入businessInvoice")
	public R<BusinessInvoice> detail(BusinessInvoice businessInvoice) {
		BusinessInvoice detail = businessInvoiceService.getOne(Condition.getQueryWrapper(businessInvoice));
		return R.data(detail);
	}

	/**
	 * 分页 商家發票信息
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入businessInvoice")
	public R<IPage<BusinessInvoice>> list(BusinessInvoice businessInvoice, Query query) {
		IPage<BusinessInvoice> pages = businessInvoiceService.page(Condition.getPage(query), Condition.getQueryWrapper(businessInvoice));
		return R.data(pages);
	}

	/**
	 * 自定义分页 商家發票信息
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入businessInvoice")
	public R<IPage<BusinessInvoiceVO>> page(BusinessInvoiceVO businessInvoice, Query query) {
		IPage<BusinessInvoiceVO> pages = businessInvoiceService.selectBusinessInvoicePage(Condition.getPage(query), businessInvoice);
		return R.data(pages);
	}

	/**
	 * 新增 商家發票信息
	 */
    @ApiLog("新增 商家發票信息")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入businessInvoice")
	public R save(@Valid @RequestBody BusinessInvoice businessInvoice) {
		return R.status(businessInvoiceService.save(businessInvoice));
	}

	/**
	 * 修改 商家發票信息
	 */
    @ApiLog("修改 商家發票信息")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入businessInvoice")
	public R update(@Valid @RequestBody BusinessInvoice businessInvoice) {
		return R.status(businessInvoiceService.updateById(businessInvoice));
	}

	/**
	 * 新增或修改 商家發票信息
	 */
    @ApiLog("新增或修改 商家發票信息")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入businessInvoice")
	public R submit(@Valid @RequestBody BusinessInvoice businessInvoice) {
		return R.status(businessInvoiceService.saveOrUpdate(businessInvoice));
	}


	/**
	 * 删除 商家發票信息
	 */
    @ApiLog("删除 商家發票信息")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(businessInvoiceService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 商家發票信息
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入businessInvoice")
    public void export(BusinessInvoice businessInvoice, HttpServletResponse response) {
        List<BusinessInvoiceExcelVo> list = businessInvoiceService.exportBusinessInvoice(businessInvoice);
        ExcelUtil.export(response, "商家發票信息" + DateUtil.time(), "商家發票信息", list, BusinessInvoiceExcelVo.class);
    }

}
