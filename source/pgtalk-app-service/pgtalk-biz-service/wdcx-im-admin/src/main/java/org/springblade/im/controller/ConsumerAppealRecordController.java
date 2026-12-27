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
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.finance.entity.ConsumerAppealRecord;
import org.springblade.im.service.IConsumerAppealRecordService;
import org.springblade.im.finance.vo.ConsumerAppealRecordVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 消费申诉记录 控制器
 *
 * @author BladeX
 * @since 2020-11-19
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/consumerappealrecord")
@Api(value = "消费申诉记录", tags = "消费申诉记录接口")
public class ConsumerAppealRecordController extends BladeController {

	private final IConsumerAppealRecordService consumerAppealRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入consumerAppealRecord")
	public R<ConsumerAppealRecord> detail(ConsumerAppealRecord consumerAppealRecord) {
		ConsumerAppealRecord detail = consumerAppealRecordService.getOne(Condition.getQueryWrapper(consumerAppealRecord));
		return R.data(detail);
	}

	/**
	 * 分页 消费申诉记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "消费申诉记录", notes = "传入consumerAppealRecord")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "userId_equal", value = "用户id", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "status_equal", value = "狀態", paramType = "query", dataType = "int"),
		@ApiImplicitParam(name = "appealType_equal", value = "申诉类型", paramType = "query", dataType = "int"),
		@ApiImplicitParam(name = "createTime_datege", value = "開始時間", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "結束時間", paramType = "query", dataType = "string"),
	})
	public R<IPage<ConsumerAppealRecord>> list(@RequestParam Map<String, Object> consumerAppealRecord, Query query) {
		QueryWrapper<ConsumerAppealRecord> queryWrapper = Condition.getQueryWrapper(consumerAppealRecord, ConsumerAppealRecord.class);
		queryWrapper.lambda().orderByDesc(ConsumerAppealRecord::getCreateTime);
		IPage<ConsumerAppealRecord> pages = consumerAppealRecordService.page(Condition.getPage(query), queryWrapper);
		return R.data(pages);
	}

	/**
	 * 自定义分页 消费申诉记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入consumerAppealRecord")
	public R<IPage<ConsumerAppealRecordVO>> page(ConsumerAppealRecordVO consumerAppealRecord, Query query) {
		IPage<ConsumerAppealRecordVO> pages = consumerAppealRecordService.selectConsumerAppealRecordPage(Condition.getPage(query), consumerAppealRecord);
		return R.data(pages);
	}

	/**
	 * 新增 消费申诉记录
	 */
    @ApiLog("新增 消费申诉记录")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入consumerAppealRecord")
	public R save(@Valid @RequestBody ConsumerAppealRecord consumerAppealRecord) {
		return R.status(consumerAppealRecordService.save(consumerAppealRecord));
	}

	/**
	 * 修改 消费申诉记录
	 */
    @ApiLog("消费申诉处理")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "消费申诉处理", notes = "传入consumerAppealRecord")
	public R update(@Valid @RequestBody ConsumerAppealRecord consumerAppealRecord) {
		consumerAppealRecord.setOperator(AuthUtil.getUserName());
		consumerAppealRecord.setCompleteTime(DateUtil.now());
		return R.status(consumerAppealRecordService.updateById(consumerAppealRecord));
	}

	/**
	 * 新增或修改 消费申诉记录
	 */
    @ApiLog("新增或修改 消费申诉记录")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入consumerAppealRecord")
	public R submit(@Valid @RequestBody ConsumerAppealRecord consumerAppealRecord) {
		return R.status(consumerAppealRecordService.saveOrUpdate(consumerAppealRecord));
	}


	/**
	 * 删除 消费申诉记录
	 */
    @ApiLog("删除 消费申诉记录")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(consumerAppealRecordService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/consumerAppealNotice")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "消费投诉通知")
	public R consumerAppealNotice() {
		List<ConsumerAppealRecord> list = consumerAppealRecordService.lambdaQuery().eq(ConsumerAppealRecord::getStatus, 0).list();
		int size = list.size();
		return R.data(size);
	}
}
