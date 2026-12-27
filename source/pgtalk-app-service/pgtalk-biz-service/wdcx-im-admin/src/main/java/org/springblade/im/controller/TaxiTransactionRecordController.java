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
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.finance.entity.TaxiTransactionRecord;
import org.springblade.im.service.ITaxiTransactionRecordService;
import org.springblade.im.finance.vo.TaxiTransactionRecordVO;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.Map;

/**
 * 的士交易记录 控制器
 *
 * @author BladeX
 * @since 2021-02-02
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/taxitransactionrecord")
@Api(value = "的士交易记录", tags = "的士交易记录接口")
public class TaxiTransactionRecordController extends BladeController {

	private final ITaxiTransactionRecordService taxiTransactionRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入taxiTransactionRecord")
	public R<TaxiTransactionRecord> detail(TaxiTransactionRecord taxiTransactionRecord) {
		TaxiTransactionRecord detail = taxiTransactionRecordService.getOne(Condition.getQueryWrapper(taxiTransactionRecord));
		return R.data(detail);
	}

	/**
	 * 分页 的士交易记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "的士交易记录", notes = "传入taxiTransactionRecord")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "userId_equal", value = "状态", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "payStatus_equal", value = "状态", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "createTime_dategt", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datelt", value = "结束时间", paramType = "query", dataType = "string"),
	})
	public R<IPage<TaxiTransactionRecord>> list(@RequestParam Map<String, Object> taxiTransactionRecord, Query query) {
		IPage<TaxiTransactionRecord> pages = taxiTransactionRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(taxiTransactionRecord, TaxiTransactionRecord.class).lambda().orderByDesc(TaxiTransactionRecord::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 的士交易记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入taxiTransactionRecord")
	public R<IPage<TaxiTransactionRecordVO>> page(TaxiTransactionRecordVO taxiTransactionRecord, Query query) {
		IPage<TaxiTransactionRecordVO> pages = taxiTransactionRecordService.selectTaxiTransactionRecordPage(Condition.getPage(query), taxiTransactionRecord);
		return R.data(pages);
	}

	/**
	 * 新增 的士交易记录
	 */
    @ApiLog("新增 的士交易记录")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入taxiTransactionRecord")
	public R save(@Valid @RequestBody TaxiTransactionRecord taxiTransactionRecord) {
		return R.status(taxiTransactionRecordService.save(taxiTransactionRecord));
	}

	/**
	 * 修改 的士交易记录
	 */
    @ApiLog("修改 的士交易记录")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入taxiTransactionRecord")
	public R update(@Valid @RequestBody TaxiTransactionRecord taxiTransactionRecord) {
		return R.status(taxiTransactionRecordService.updateById(taxiTransactionRecord));
	}

	/**
	 * 新增或修改 的士交易记录
	 */
    @ApiLog("新增或修改 的士交易记录")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入taxiTransactionRecord")
	public R submit(@Valid @RequestBody TaxiTransactionRecord taxiTransactionRecord) {
		return R.status(taxiTransactionRecordService.saveOrUpdate(taxiTransactionRecord));
	}


	/**
	 * 删除 的士交易记录
	 */
    @ApiLog("删除 的士交易记录")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(taxiTransactionRecordService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/export")
	@ApiOperationSupport(order =4)
	@ApiImplicitParams({
		@ApiImplicitParam(name = "payStatus_equal", value = "状态", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "createTime_dategt", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datelt", value = "结束时间", paramType = "query", dataType = "string"),
	})
	@ApiOperation(value = "导出结算记录", notes = "传入taxiTransactionRecord")
	public void export(@ApiIgnore @RequestParam Map<String, Object> taxiTransactionRecord, HttpServletResponse response) {
		String csv = taxiTransactionRecordService.createTransactionInfo(taxiTransactionRecord);
		try {
			response.setContentType("application/vnd.ms-excel;charset=GBK");
			response.getWriter().write(csv);
			String fileName = "PGTALK" + DateUtil.format(DateUtil.now(), "yyyyMMdd");
			response.addHeader("Content-Disposition","attachment;filename="+new String(fileName.getBytes("UTF-8"),"ISO8859-1")+".csv");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	@ApiLog("結算")
	@GetMapping("/settlement")
	@ApiOperation(value = "结算")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "date", value = "日期", paramType = "query", dataType = "string"),
	})
	public R settlement(@ApiIgnore @RequestParam Map<String, Object> taxiTransactionRecord) {
		return taxiTransactionRecordService.settlement(taxiTransactionRecord);
	}
}
