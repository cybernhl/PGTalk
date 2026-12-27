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
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.finance.entity.ConsumerRefundRecord;
import org.springblade.im.service.IConsumerRefundRecordService;
import org.springblade.im.finance.vo.ConsumerRefundRecordVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 消费退款记录 控制器
 *
 * @author BladeX
 * @since 2021-03-22
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/consumerrefundrecord")
@Api(value = "消费退款记录", tags = "消费退款记录接口")
public class ConsumerRefundRecordController extends BladeController {

	private final IConsumerRefundRecordService consumerRefundRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入consumerRefundRecord")
	public R<ConsumerRefundRecord> detail(ConsumerRefundRecord consumerRefundRecord) {
		ConsumerRefundRecord detail = consumerRefundRecordService.getOne(Condition.getQueryWrapper(consumerRefundRecord));
		return R.data(detail);
	}

	/**
	 * 分页 消费退款记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "消费退款列表", notes = "传入consumerRefundRecord")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "payType_equal", value = "订单类型 0 PGP 1 信用卡", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "refundStatus_equal", value = "退款状态 0 待处理 1 成功", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
	})
	public R<IPage<ConsumerRefundRecord>> list(@RequestParam Map<String, Object> consumerRefundRecord, Query query) {
		IPage<ConsumerRefundRecord> pages = consumerRefundRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(consumerRefundRecord, ConsumerRefundRecord.class).lambda().orderByDesc(ConsumerRefundRecord::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 消费退款记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入consumerRefundRecord")
	public R<IPage<ConsumerRefundRecordVO>> page(ConsumerRefundRecordVO consumerRefundRecord, Query query) {
		IPage<ConsumerRefundRecordVO> pages = consumerRefundRecordService.selectConsumerRefundRecordPage(Condition.getPage(query), consumerRefundRecord);
		return R.data(pages);
	}

	/**
	 * 新增 消费退款记录
	 */
	@ApiLog("新增 消费退款记录")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入consumerRefundRecord")
	public R save(@Valid @RequestBody ConsumerRefundRecord consumerRefundRecord) {
		consumerRefundRecord.setOperator(AuthUtil.getUserName());
		consumerRefundRecord.setUpdateTime(LocalDateTime.now());
		consumerRefundRecord.setCreateTime(LocalDateTime.now());
		return R.status(consumerRefundRecordService.save(consumerRefundRecord));
	}

	/**
	 * 修改 消费退款记录
	 */
	@ApiLog("修改 消费退款记录")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入consumerRefundRecord")
	public R update(@Valid @RequestBody ConsumerRefundRecord consumerRefundRecord) {
		consumerRefundRecord.setOperator(AuthUtil.getUserName());
		consumerRefundRecord.setUpdateTime(LocalDateTime.now());
		return consumerRefundRecordService.processRefund(consumerRefundRecord);
	}

	/**
	 * 新增或修改 消费退款记录
	 */
	@ApiLog("修改 消费退款记录")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入consumerRefundRecord")
	public R submit(@Valid @RequestBody ConsumerRefundRecord consumerRefundRecord) {
		consumerRefundRecord.setOperator(AuthUtil.getUserName());
		consumerRefundRecord.setUpdateTime(LocalDateTime.now());
		return R.status(consumerRefundRecordService.saveOrUpdate(consumerRefundRecord));
	}


	/**
	 * 删除 消费退款记录
	 */
	@ApiLog("删除 消费退款记录")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(consumerRefundRecordService.removeByIds(Func.toLongList(ids)));
	}


}
