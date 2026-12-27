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

import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.live.entity.AppPurchaseRechargeRecord;
import org.springblade.im.live.vo.AppPurchaseRechargeRecordVO;
import org.springblade.im.service.IAppPurchaseRechargeRecordService;
import org.springblade.core.boot.ctrl.BladeController;

/**
 * 应用内购充值记录 控制器
 *
 * @author BladeX
 * @since 2021-05-31
 */
@RestController
@AllArgsConstructor
@RequestMapping("/apppurchaserechargerecord")
@Api(value = "应用内购充值记录", tags = "应用内购充值记录接口")
public class AppPurchaseRechargeRecordController extends BladeController {

	private final IAppPurchaseRechargeRecordService appPurchaseRechargeRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入appPurchaseRechargeRecord")
	public R<AppPurchaseRechargeRecord> detail(AppPurchaseRechargeRecord appPurchaseRechargeRecord) {
		AppPurchaseRechargeRecord detail = appPurchaseRechargeRecordService.getOne(Condition.getQueryWrapper(appPurchaseRechargeRecord));
		return R.data(detail);
	}

	/**
	 * 分页 应用内购充值记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入appPurchaseRechargeRecord")
	public R<IPage<AppPurchaseRechargeRecord>> list(AppPurchaseRechargeRecord appPurchaseRechargeRecord, Query query) {
		IPage<AppPurchaseRechargeRecord> pages = appPurchaseRechargeRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(appPurchaseRechargeRecord));
		return R.data(pages);
	}

	/**
	 * 自定义分页 应用内购充值记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入appPurchaseRechargeRecord")
	public R<IPage<AppPurchaseRechargeRecordVO>> page(AppPurchaseRechargeRecordVO appPurchaseRechargeRecord, Query query) {
		IPage<AppPurchaseRechargeRecordVO> pages = appPurchaseRechargeRecordService.selectAppPurchaseRechargeRecordPage(Condition.getPage(query), appPurchaseRechargeRecord);
		return R.data(pages);
	}

	/**
	 * 新增 应用内购充值记录
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入appPurchaseRechargeRecord")
	public R save(@Valid @RequestBody AppPurchaseRechargeRecord appPurchaseRechargeRecord) {
		return R.status(appPurchaseRechargeRecordService.save(appPurchaseRechargeRecord));
	}

	/**
	 * 修改 应用内购充值记录
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入appPurchaseRechargeRecord")
	public R update(@Valid @RequestBody AppPurchaseRechargeRecord appPurchaseRechargeRecord) {
		return R.status(appPurchaseRechargeRecordService.updateById(appPurchaseRechargeRecord));
	}

	/**
	 * 新增或修改 应用内购充值记录
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入appPurchaseRechargeRecord")
	public R submit(@Valid @RequestBody AppPurchaseRechargeRecord appPurchaseRechargeRecord) {
		return R.status(appPurchaseRechargeRecordService.saveOrUpdate(appPurchaseRechargeRecord));
	}


	/**
	 * 删除 应用内购充值记录
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(appPurchaseRechargeRecordService.removeByIds(Func.toLongList(ids)));
	}


}
