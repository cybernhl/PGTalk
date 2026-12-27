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
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.finance.entity.TaxiTransactionCallbackRecord;
import org.springblade.im.service.ITaxiTransactionCallbackRecordService;
import org.springblade.im.finance.vo.TaxiTransactionCallbackRecordVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 的士交易回调记录 控制器
 *
 * @author BladeX
 * @since 2021-02-02
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/taxitransactioncallbackrecord")
@Api(value = "的士交易回调记录", tags = "的士交易回调记录接口")
public class TaxiTransactionCallbackRecordController extends BladeController {

	private final ITaxiTransactionCallbackRecordService taxiTransactionCallbackRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入taxiTransactionCallbackRecord")
	public R<TaxiTransactionCallbackRecord> detail(TaxiTransactionCallbackRecord taxiTransactionCallbackRecord) {
		TaxiTransactionCallbackRecord detail = taxiTransactionCallbackRecordService.getOne(Condition.getQueryWrapper(taxiTransactionCallbackRecord));
		return R.data(detail);
	}

	/**
	 * 分页 的士交易回调记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入taxiTransactionCallbackRecord")
	public R<IPage<TaxiTransactionCallbackRecord>> list(TaxiTransactionCallbackRecord taxiTransactionCallbackRecord, Query query) {
		IPage<TaxiTransactionCallbackRecord> pages = taxiTransactionCallbackRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(taxiTransactionCallbackRecord));
		return R.data(pages);
	}

	/**
	 * 自定义分页 的士交易回调记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入taxiTransactionCallbackRecord")
	public R<IPage<TaxiTransactionCallbackRecordVO>> page(TaxiTransactionCallbackRecordVO taxiTransactionCallbackRecord, Query query) {
		IPage<TaxiTransactionCallbackRecordVO> pages = taxiTransactionCallbackRecordService.selectTaxiTransactionCallbackRecordPage(Condition.getPage(query), taxiTransactionCallbackRecord);
		return R.data(pages);
	}

	/**
	 * 新增 的士交易回调记录
	 */
    @ApiLog("新增 的士交易回调记录")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入taxiTransactionCallbackRecord")
	public R save(@Valid @RequestBody TaxiTransactionCallbackRecord taxiTransactionCallbackRecord) {
		return R.status(taxiTransactionCallbackRecordService.save(taxiTransactionCallbackRecord));
	}

	/**
	 * 修改 的士交易回调记录
	 */
    @ApiLog("修改 的士交易回调记录")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入taxiTransactionCallbackRecord")
	public R update(@Valid @RequestBody TaxiTransactionCallbackRecord taxiTransactionCallbackRecord) {
		return R.status(taxiTransactionCallbackRecordService.updateById(taxiTransactionCallbackRecord));
	}

	/**
	 * 新增或修改 的士交易回调记录
	 */
    @ApiLog("新增或修改 的士交易回调记录")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入taxiTransactionCallbackRecord")
	public R submit(@Valid @RequestBody TaxiTransactionCallbackRecord taxiTransactionCallbackRecord) {
		return R.status(taxiTransactionCallbackRecordService.saveOrUpdate(taxiTransactionCallbackRecord));
	}


	/**
	 * 删除 的士交易回调记录
	 */
    @ApiLog("删除 的士交易回调记录")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(taxiTransactionCallbackRecordService.removeByIds(Func.toLongList(ids)));
	}


}
