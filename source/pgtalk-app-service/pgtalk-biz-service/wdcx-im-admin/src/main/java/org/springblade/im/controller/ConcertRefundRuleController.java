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

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import lombok.AllArgsConstructor;
import javax.validation.Valid;

import org.springblade.common.enums.YesNoEnum;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.ConcertRefundRuleDTO;
import org.springblade.im.activity.entity.ConcertTicket;
import org.springblade.im.model.dto.ConcertRefundDTO;
import org.springframework.web.bind.annotation.*;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.im.excel.ConcertRefundRuleExcelVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.activity.entity.ConcertRefundRule;
import org.springblade.im.activity.vo.ConcertRefundRuleVO;
import org.springblade.im.service.IConcertRefundRuleService;
import org.springblade.core.boot.ctrl.BladeController;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 演唱會退票規則 控制器
 *
 * @author BladeX
 * @since 2022-03-23
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/concertrefundrule")
@Api(value = "演唱會退票規則", tags = "演唱會退票規則接口")
public class ConcertRefundRuleController extends BladeController {

	private final IConcertRefundRuleService concertRefundRuleService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入concertRefundRule")
	public R detail(Long activityId) {
		ConcertRefundDTO detail = concertRefundRuleService.detailConcertRefundRule(activityId);
		return R.data(detail);
	}

	/**
	 * 分页 演唱會退票規則
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入concertRefundRule")
	public R<IPage<ConcertRefundRule>> list(ConcertRefundRule concertRefundRule, Query query) {
		IPage<ConcertRefundRule> pages = concertRefundRuleService.page(Condition.getPage(query), Condition.getQueryWrapper(concertRefundRule));
		return R.data(pages);
	}

	/**
	 * 自定义分页 演唱會退票規則
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入concertRefundRule")
	public R<IPage<ConcertRefundRuleVO>> page(ConcertRefundRuleVO concertRefundRule, Query query) {
		IPage<ConcertRefundRuleVO> pages = concertRefundRuleService.selectConcertRefundRulePage(Condition.getPage(query), concertRefundRule);
		return R.data(pages);
	}

	/**
	 * 新增 演唱會退票規則
	 */
    @ApiLog("新增 演唱會退票規則")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入concertRefundRule")
	public R save(@Valid @RequestBody ConcertRefundDTO concertRefundDTO) {
		return R.status(concertRefundRuleService.saveConcertRefundRule(concertRefundDTO));
	}

	/**
	 * 修改 演唱會退票規則
	 */
    @ApiLog("修改 演唱會退票規則")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入concertRefundRule")
	public R update(@Valid @RequestBody ConcertRefundRule concertRefundRule) {
		return R.status(concertRefundRuleService.updateById(concertRefundRule));
	}

	/**
	 * 新增或修改 演唱會退票規則
	 */
    @ApiLog("新增或修改 演唱會退票規則")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入concertRefundRule")
	public R submit(@Valid @RequestBody ConcertRefundDTO concertRefundDTO) {
		return R.status(concertRefundRuleService.submitConcertTicket(concertRefundDTO));
	}


	/**
	 * 删除 演唱會退票規則
	 */
    @ApiLog("删除 演唱會退票規則")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(concertRefundRuleService.update(Wrappers.<ConcertRefundRule>lambdaUpdate().in(ConcertRefundRule::getId,Func.toLongList(ids)).set(ConcertRefundRule::getIsDeleted, YesNoEnum.是.getCode())));
	}


    /**
     * 导出 演唱會退票規則
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入concertRefundRule")
    public void export(ConcertRefundRule concertRefundRule, HttpServletResponse response) {
        List<ConcertRefundRuleExcelVo> list = concertRefundRuleService.exportConcertRefundRule(concertRefundRule);
        ExcelUtil.export(response, "演唱會退票規則" + DateUtil.time(), "演唱會退票規則", list, ConcertRefundRuleExcelVo.class);
    }

}
