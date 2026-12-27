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
import org.springblade.im.excel.BusinessAgentWithdrawDetailExcelVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.finance.entity.BusinessAgentWithdrawDetail;
import org.springblade.im.finance.vo.BusinessAgentWithdrawDetailVO;
import org.springblade.im.service.IBusinessAgentWithdrawDetailService;
import org.springblade.core.boot.ctrl.BladeController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 商家代理商结算报表明细 控制器
 *
 * @author BladeX
 * @since 2021-08-26
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/businessagentwithdrawdetail")
@Api(value = "商家代理商结算报表明细", tags = "商家代理商结算报表明细接口")
public class BusinessAgentWithdrawDetailController extends BladeController {

	private final IBusinessAgentWithdrawDetailService businessAgentWithdrawDetailService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入businessAgentWithdrawDetail")
	public R<BusinessAgentWithdrawDetail> detail(BusinessAgentWithdrawDetail businessAgentWithdrawDetail) {
		BusinessAgentWithdrawDetail detail = businessAgentWithdrawDetailService.getOne(Condition.getQueryWrapper(businessAgentWithdrawDetail));
		return R.data(detail);
	}

	/**
	 * 分页 商家代理商结算报表明细
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入businessAgentWithdrawDetail")
	public R<IPage<BusinessAgentWithdrawDetail>> list(BusinessAgentWithdrawDetail businessAgentWithdrawDetail, Query query) {
		IPage<BusinessAgentWithdrawDetail> pages = businessAgentWithdrawDetailService.page(Condition.getPage(query), Condition.getQueryWrapper(businessAgentWithdrawDetail));
		return R.data(pages);
	}

	/**
	 * 自定义分页 商家代理商结算报表明细
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入businessAgentWithdrawDetail")
	public R<IPage<BusinessAgentWithdrawDetailVO>> page(BusinessAgentWithdrawDetailVO businessAgentWithdrawDetail, Query query) {
		IPage<BusinessAgentWithdrawDetailVO> pages = businessAgentWithdrawDetailService.selectBusinessAgentWithdrawDetailPage(Condition.getPage(query), businessAgentWithdrawDetail);
		return R.data(pages);
	}

	/**
	 * 新增 商家代理商结算报表明细
	 */
    @ApiLog("新增 商家代理商结算报表明细")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入businessAgentWithdrawDetail")
	public R save(@Valid @RequestBody BusinessAgentWithdrawDetail businessAgentWithdrawDetail) {
		return R.status(businessAgentWithdrawDetailService.save(businessAgentWithdrawDetail));
	}

	/**
	 * 修改 商家代理商结算报表明细
	 */
    @ApiLog("修改 商家代理商结算报表明细")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入businessAgentWithdrawDetail")
	public R update(@Valid @RequestBody BusinessAgentWithdrawDetail businessAgentWithdrawDetail) {
		return R.status(businessAgentWithdrawDetailService.updateById(businessAgentWithdrawDetail));
	}

	/**
	 * 新增或修改 商家代理商结算报表明细
	 */
    @ApiLog("新增或修改 商家代理商结算报表明细")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入businessAgentWithdrawDetail")
	public R submit(@Valid @RequestBody BusinessAgentWithdrawDetail businessAgentWithdrawDetail) {
		return R.status(businessAgentWithdrawDetailService.saveOrUpdate(businessAgentWithdrawDetail));
	}


	/**
	 * 删除 商家代理商结算报表明细
	 */
    @ApiLog("删除 商家代理商结算报表明细")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(businessAgentWithdrawDetailService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 商家代理商结算报表明细
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入businessAgentWithdrawDetail")
    public void export(BusinessAgentWithdrawDetailVO businessAgentWithdrawDetail, HttpServletResponse response) {
        List<BusinessAgentWithdrawDetailExcelVo> list = businessAgentWithdrawDetailService.exportBusinessAgentWithdrawDetail(businessAgentWithdrawDetail);
        ExcelUtil.export(response, "商家代理商结算报表明细" + DateUtil.time(), "商家代理商结算报表明细", list, BusinessAgentWithdrawDetailExcelVo.class);
    }

}
