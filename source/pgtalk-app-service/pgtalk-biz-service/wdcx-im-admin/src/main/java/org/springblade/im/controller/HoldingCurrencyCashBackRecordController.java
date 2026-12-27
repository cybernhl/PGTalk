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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import io.swagger.annotations.*;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import lombok.AllArgsConstructor;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.HoldingCurrencyCashBackRecordExcelVo;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.activity.entity.HoldingCurrencyCashBackRecord;
import org.springblade.im.activity.vo.HoldingCurrencyCashBackRecordVO;
import org.springblade.im.service.IHoldingCurrencyCashBackRecordService;
import org.springblade.core.boot.ctrl.BladeController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;
import java.util.Map;

/**
 * 持币返利记录表 控制器
 *
 * @author BladeX
 * @since 2020-06-12
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/holdingcurrencycashbackrecord")
@Api(value = "持币返利记录表", tags = "持币返利记录表接口")
public class HoldingCurrencyCashBackRecordController extends BladeController {

	private final IHoldingCurrencyCashBackRecordService holdingCurrencyCashBackRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入holdingCurrencyCashBackRecord")
	public R<HoldingCurrencyCashBackRecord> detail(HoldingCurrencyCashBackRecord holdingCurrencyCashBackRecord) {
		HoldingCurrencyCashBackRecord detail = holdingCurrencyCashBackRecordService.getOne(Condition.getQueryWrapper(holdingCurrencyCashBackRecord));
		return R.data(detail);
	}

	/**
	 * 分页 持币返利记录表
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "持仓返利记录", notes = "传入holdingCurrencyCashBackRecord")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "userId_equal", value = "用户id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "associateId_equal", value = "钱包id", paramType = "query", dataType = "string"),
	})
	public R<IPage<HoldingCurrencyCashBackRecord>> list(@ApiIgnore @RequestParam Map<String, Object> holdingCurrencyCashBackRecord, Query query) {
		QueryWrapper<HoldingCurrencyCashBackRecord> queryWrapper = Condition.getQueryWrapper(holdingCurrencyCashBackRecord, HoldingCurrencyCashBackRecord.class);
		queryWrapper.lambda().orderByDesc(HoldingCurrencyCashBackRecord::getCreateTime);
		IPage<HoldingCurrencyCashBackRecord> pages = holdingCurrencyCashBackRecordService.page(Condition.getPage(query), queryWrapper);
		return R.data(pages);
	}

	/**
	 * 自定义分页 持币返利记录表
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入holdingCurrencyCashBackRecord")
	public R<IPage<HoldingCurrencyCashBackRecordVO>> page(HoldingCurrencyCashBackRecordVO holdingCurrencyCashBackRecord, Query query) {
		IPage<HoldingCurrencyCashBackRecordVO> pages = holdingCurrencyCashBackRecordService.selectHoldingCurrencyCashBackRecordPage(Condition.getPage(query), holdingCurrencyCashBackRecord);
		return R.data(pages);
	}

	/**
	 * 新增 持币返利记录表
	 */
    @ApiLog("新增 持币返利记录表")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入holdingCurrencyCashBackRecord")
	public R save(@Valid @RequestBody HoldingCurrencyCashBackRecord holdingCurrencyCashBackRecord) {
		return R.status(holdingCurrencyCashBackRecordService.save(holdingCurrencyCashBackRecord));
	}

	/**
	 * 修改 持币返利记录表
	 */
    @ApiLog("修改 持币返利记录表")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入holdingCurrencyCashBackRecord")
	public R update(@Valid @RequestBody HoldingCurrencyCashBackRecord holdingCurrencyCashBackRecord) {
		return R.status(holdingCurrencyCashBackRecordService.updateById(holdingCurrencyCashBackRecord));
	}

	/**
	 * 新增或修改 持币返利记录表
	 */
    @ApiLog("新增或修改 持币返利记录表")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入holdingCurrencyCashBackRecord")
	public R submit(@Valid @RequestBody HoldingCurrencyCashBackRecord holdingCurrencyCashBackRecord) {
		return R.status(holdingCurrencyCashBackRecordService.saveOrUpdate(holdingCurrencyCashBackRecord));
	}


	/**
	 * 删除 持币返利记录表
	 */
    @ApiLog("删除 持币返利记录表")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(holdingCurrencyCashBackRecordService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/export")
	@ApiOperationSupport(order =4)
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "userId_equal", value = "用户id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "associateId_equal", value = "钱包id", paramType = "query", dataType = "string"),
	})
	@ApiOperation(value = "导出持仓返利记录", notes = "传入holdingCurrencyCashBackRecord")
	public void export(@ApiIgnore @RequestParam Map<String, Object> holdingCurrencyCashBackRecord, HttpServletResponse response){
		QueryWrapper<HoldingCurrencyCashBackRecord> queryWrapper = Condition.getQueryWrapper(holdingCurrencyCashBackRecord, HoldingCurrencyCashBackRecord.class);
		queryWrapper.lambda().orderByDesc(HoldingCurrencyCashBackRecord::getCreateTime);
		List<HoldingCurrencyCashBackRecordExcelVo> list = holdingCurrencyCashBackRecordService.exportHoldingCurrencyCashBackRecord(queryWrapper);
		ExcelUtil.export(response, "持仓记录記錄" + DateUtil.time(), "持仓返利記錄", list, HoldingCurrencyCashBackRecordExcelVo.class);
	}
}
