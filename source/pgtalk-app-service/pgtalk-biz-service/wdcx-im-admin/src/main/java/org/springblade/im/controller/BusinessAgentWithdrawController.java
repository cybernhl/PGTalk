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
import io.swagger.annotations.*;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.finance.entity.BusinessAgentWithdraw;
import org.springblade.im.excel.BusinessAgentWithdrawExcelVo;
import org.springblade.im.model.vo.WithdrawDetailDTO;
import org.springblade.im.service.IBusinessAgentWithdrawService;
import org.springblade.im.finance.vo.BusinessAgentWithdrawDetailVO;
import org.springblade.im.finance.vo.BusinessAgentWithdrawVO;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 商家代理商结算报表 控制器
 *
 * @author BladeX
 * @since 2021-08-26
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/businessagentwithdraw")
@Api(value = "商家代理商结算报表", tags = "商家代理商结算报表接口")
public class BusinessAgentWithdrawController extends BladeController {

	private final IBusinessAgentWithdrawService businessAgentWithdrawService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入businessAgentWithdraw")
	public R<BusinessAgentWithdraw> detail(BusinessAgentWithdraw businessAgentWithdraw) {
		BusinessAgentWithdraw detail = businessAgentWithdrawService.getOne(Condition.getQueryWrapper(businessAgentWithdraw));
		return R.data(detail);
	}

	/**
	 * 分页 商家代理商结算报表
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入businessAgentWithdraw")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "userId_equal", value = "主播Id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status_equal", value = "状态 0 待审核 1 审核成功 2 审核失败 3 结算已完成", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "checkoutPeriod_equal", value = "结算类型 1 每周 2 每半月 3 每月", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "id", value = "结算单号", paramType = "query", dataType = "string"),
	})
	public R<IPage<BusinessAgentWithdraw>> list(@ApiIgnore @RequestParam Map<String, Object> businessAgentWithdraw, Query query) {
		IPage<BusinessAgentWithdraw> pages = businessAgentWithdrawService.page(Condition.getPage(query),
			Condition.getQueryWrapper(businessAgentWithdraw, BusinessAgentWithdraw.class).lambda().orderByDesc(BusinessAgentWithdraw::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 商家代理商结算报表
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入businessAgentWithdraw")
	public R<IPage<BusinessAgentWithdrawVO>> page(@ApiIgnore @RequestParam Map<String, Object> businessAgentWithdraw, Query query) {
		IPage<BusinessAgentWithdrawVO> pages = businessAgentWithdrawService.selectBusinessAgentWithdrawPage(Condition.getPage(query),
			Condition.getQueryWrapper(businessAgentWithdraw, BusinessAgentWithdrawVO.class).lambda().orderByDesc(BusinessAgentWithdrawVO::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 新增 商家代理商结算报表
	 */
    @ApiLog("新增 商家代理商结算报表")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入businessAgentWithdraw")
	public R save(@Valid @RequestBody BusinessAgentWithdraw businessAgentWithdraw) {
		return R.status(businessAgentWithdrawService.save(businessAgentWithdraw));
	}

	/**
	 * 修改 商家代理商结算报表
	 */
    @ApiLog("修改 商家代理商结算报表")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入businessAgentWithdraw")
	public R update(@Valid @RequestBody BusinessAgentWithdraw businessAgentWithdraw) {
		businessAgentWithdraw.setCompleteTime(LocalDateTime.now());
		return R.status(businessAgentWithdrawService.updateById(businessAgentWithdraw));
	}

	/**
	 * 新增或修改 商家代理商结算报表
	 */
    @ApiLog("新增或修改 商家代理商结算报表")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入businessAgentWithdraw")
	public R submit(@Valid @RequestBody BusinessAgentWithdraw businessAgentWithdraw) {
		return businessAgentWithdrawService.submit(businessAgentWithdraw);
	}


	/**
	 * 删除 商家代理商结算报表
	 */
    @ApiLog("删除 商家代理商结算报表")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(businessAgentWithdrawService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/businessWithdrawDetailList")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "商家提现详情", notes = "传入liveWithdraw")
	public R<IPage<BusinessAgentWithdrawDetailVO>> page(Query query, WithdrawDetailDTO withdrawDetailDTO) {
		return R.data(businessAgentWithdrawService.selectWithdrawDetailList(Condition.getPage(query), withdrawDetailDTO));
	}


    /**
     * 导出 商家代理商结算报表
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入businessAgentWithdraw")
    public void export(BusinessAgentWithdrawVO businessAgentWithdraw, HttpServletResponse response) {
        List<BusinessAgentWithdrawExcelVo> list = businessAgentWithdrawService.exportBusinessAgentWithdraw(businessAgentWithdraw);
        ExcelUtil.export(response, "商家代理商结算报表" + DateUtil.time(), "商家代理商结算报表", list, BusinessAgentWithdrawExcelVo.class);
    }

}
