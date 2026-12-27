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
import org.springblade.im.operation.entity.BroadcastMessage;
import org.springblade.im.service.IBroadcastMessageService;
import org.springblade.im.operation.vo.BroadcastMessageVO;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.Map;

/**
 * 广播消息管理 控制器
 *
 * @author BladeX
 * @since 2021-03-31
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/broadcastmessage")
@Api(value = "广播消息管理", tags = "广播消息管理接口")
public class BroadcastMessageController extends BladeController {

	private final IBroadcastMessageService broadcastMessageService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入broadcastMessage")
	public R<BroadcastMessage> detail(BroadcastMessage broadcastMessage) {
		BroadcastMessage detail = broadcastMessageService.getOne(Condition.getQueryWrapper(broadcastMessage));
		return R.data(detail);
	}

	/**
	 * 分页 广播消息管理
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "推播管理", notes = "传入broadcastMessage")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "sendType_equal", value = "发布类型", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "publishFlag_equal", value = "发布状态", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
	})
	public R<IPage<BroadcastMessage>> list(@ApiIgnore @RequestParam Map<String, Object> broadcastMessage, Query query) {
		IPage<BroadcastMessage> pages = broadcastMessageService.page(Condition.getPage(query), Condition.getQueryWrapper(broadcastMessage, BroadcastMessage.class)
			.lambda()
			.orderByDesc(BroadcastMessage::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 广播消息管理
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入broadcastMessage")
	public R<IPage<BroadcastMessageVO>> page(BroadcastMessageVO broadcastMessage, Query query) {
		IPage<BroadcastMessageVO> pages = broadcastMessageService.selectBroadcastMessagePage(Condition.getPage(query), broadcastMessage);
		return R.data(pages);
	}

	/**
	 * 新增 广播消息管理
	 */
    @ApiLog("新增 广播消息管理")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入broadcastMessage")
	public R save(@Valid @RequestBody BroadcastMessage broadcastMessage) {
		return R.status(broadcastMessageService.save(broadcastMessage));
	}

	/**
	 * 修改 广播消息管理
	 */
    @ApiLog("取消广播消息")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "取消广播消息", notes = "传入broadcastMessage")
	public R update(@Valid @RequestBody BroadcastMessage broadcastMessage) {
		return R.status(broadcastMessageService.updateById(broadcastMessage));
	}

	/**
	 * 新增或修改 广播消息管理
	 */
    @ApiLog("新增或编辑广播消息")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或编辑广播消息", notes = "传入broadcastMessage")
	public R submit(@Valid @RequestBody BroadcastMessage broadcastMessage) {
		return broadcastMessageService.submit(broadcastMessage);
	}


	/**
	 * 删除 广播消息管理
	 */
    @ApiLog("删除 广播消息管理")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(broadcastMessageService.removeByIds(Func.toLongList(ids)));
	}


}
