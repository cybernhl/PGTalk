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
import org.springblade.core.tool.utils.Func;
import org.springblade.im.finance.entity.ConsumerTransferRecord;
import org.springblade.im.service.IConsumerTransferRecordService;
import org.springblade.im.finance.vo.ConsumerTransferRecordVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * 消费转账记录 控制器
 *
 * @author BladeX
 * @since 2021-03-22
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/consumertransferrecord")
@Api(value = "消费转账记录", tags = "消费转账记录接口")
public class ConsumerTransferRecordController extends BladeController {

	private final IConsumerTransferRecordService consumerTransferRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入consumerTransferRecord")
	public R<ConsumerTransferRecord> detail(ConsumerTransferRecord consumerTransferRecord) {
		ConsumerTransferRecord detail = consumerTransferRecordService.getOne(Condition.getQueryWrapper(consumerTransferRecord));
		return R.data(detail);
	}

	/**
	 * 分页 消费转账记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "消费转账列表", notes = "传入consumerTransferRecord")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "id_equal", value = "流水号", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
	})
	public R<IPage<ConsumerTransferRecord>> list(@RequestParam Map<String, Object> consumerTransferRecord, Query query) {
		IPage<ConsumerTransferRecord> pages = consumerTransferRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(consumerTransferRecord, ConsumerTransferRecord.class).lambda().orderByDesc(ConsumerTransferRecord::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 消费转账记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入consumerTransferRecord")
	public R<IPage<ConsumerTransferRecordVO>> page(ConsumerTransferRecordVO consumerTransferRecord, Query query) {
		IPage<ConsumerTransferRecordVO> pages = consumerTransferRecordService.selectConsumerTransferRecordPage(Condition.getPage(query), consumerTransferRecord);
		return R.data(pages);
	}

	/**
	 * 新增 消费转账记录
	 */
	@ApiLog("新增 消费转账记录")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入consumerTransferRecord")
	public R save(@Valid @RequestBody ConsumerTransferRecord consumerTransferRecord) {
		return R.status(consumerTransferRecordService.save(consumerTransferRecord));
	}

	/**
	 * 修改 消费转账记录
	 */
	@ApiLog("修改 消费转账记录")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入consumerTransferRecord")
	public R update(@Valid @RequestBody ConsumerTransferRecord consumerTransferRecord) {
		return R.status(consumerTransferRecordService.updateById(consumerTransferRecord));
	}

	/**
	 * 新增或修改 消费转账记录
	 */
	@ApiLog("新增或修改 消费转账记录")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入consumerTransferRecord")
	public R submit(@Valid @RequestBody ConsumerTransferRecord consumerTransferRecord) {
		return R.status(consumerTransferRecordService.saveOrUpdate(consumerTransferRecord));
	}


	/**
	 * 删除 消费转账记录
	 */
	@ApiLog("删除 消费转账记录")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(consumerTransferRecordService.removeByIds(Func.toLongList(ids)));
	}


}
