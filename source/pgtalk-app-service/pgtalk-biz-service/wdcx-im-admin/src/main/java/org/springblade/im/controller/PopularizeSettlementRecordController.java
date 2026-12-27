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
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.PopularizeSettlementRecordDTO;
import org.springblade.im.activity.entity.PopularizeSettlementRecord;
import org.springblade.im.activity.enums.PopularizeSettlementStatus;
import org.springblade.im.activity.vo.PopularizeSettlementRecordVO;
import org.springblade.im.service.IPopularizeSettlementRecordService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;

/**
 * 推广结算记录 控制器
 *
 * @author BladeX
 * @since 2021-06-02
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/popularizesettlementrecord")
@Api(value = "推广结算记录", tags = "推广结算记录接口")
public class PopularizeSettlementRecordController extends BladeController {

	private final IPopularizeSettlementRecordService popularizeSettlementRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入popularizeSettlementRecord")
	public R<PopularizeSettlementRecord> detail(PopularizeSettlementRecord popularizeSettlementRecord) {
		PopularizeSettlementRecord detail = popularizeSettlementRecordService.getOne(Condition.getQueryWrapper(popularizeSettlementRecord));
		return R.data(detail);
	}

	/**
	 * 分页 推广结算记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入popularizeSettlementRecord")
	public R<IPage<PopularizeSettlementRecord>> list(PopularizeSettlementRecord popularizeSettlementRecord, Query query) {
		IPage<PopularizeSettlementRecord> pages = popularizeSettlementRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(popularizeSettlementRecord));
		return R.data(pages);
	}

	/**
	 * 自定义分页 推广结算记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "推广结算记录", notes = "传入popularizeSettlementRecord")
	public R<IPage<PopularizeSettlementRecordVO>> page(PopularizeSettlementRecordDTO popularizeSettlementRecord, Query query) {
		IPage<PopularizeSettlementRecordVO> pages = popularizeSettlementRecordService.selectPopularizeSettlementRecordPage(Condition.getPage(query), popularizeSettlementRecord);
		return R.data(pages);
	}

	/**
	 * 新增 推广结算记录
	 */
	@ApiLog("新增 推广结算记录")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入popularizeSettlementRecord")
	public R save(@Valid @RequestBody PopularizeSettlementRecord popularizeSettlementRecord) {
		return R.status(popularizeSettlementRecordService.save(popularizeSettlementRecord));
	}

	/**
	 * 修改 推广结算记录
	 */
	@ApiLog("修改 推广结算记录")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入popularizeSettlementRecord")
	public R update(@Valid @RequestBody PopularizeSettlementRecord popularizeSettlementRecord) {
		return R.status(popularizeSettlementRecordService.updateById(popularizeSettlementRecord));
	}

	/**
	 * 新增或修改 推广结算记录
	 */
	@ApiLog("新增或修改 推广结算记录")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "立刻处理", notes = "传入popularizeSettlementRecord")
	public R submit(@Valid @RequestBody PopularizeSettlementRecord popularizeSettlementRecord) {
		popularizeSettlementRecord.setOperator(AuthUtil.getUserName());
		popularizeSettlementRecord.setUpdateTime(LocalDateTime.now());
		if (!PopularizeSettlementStatus.已结算.getCode().equals(popularizeSettlementRecord.getStatus())) {
			popularizeSettlementRecord.setReviewTime(LocalDateTime.now());
		}
		return R.status(popularizeSettlementRecordService.saveOrUpdate(popularizeSettlementRecord));
	}


	/**
	 * 删除 推广结算记录
	 */
	@ApiLog("删除 推广结算记录")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(popularizeSettlementRecordService.removeByIds(Func.toLongList(ids)));
	}


}
