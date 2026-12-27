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
import org.springblade.im.live.entity.LiveAgent;
import org.springblade.im.live.vo.LiveAgentVO;
import org.springblade.im.service.IBusinessService;
import org.springblade.im.service.ILiveAgentService;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.Map;

/**
 * 直播声聊代理商 控制器
 *
 * @author BladeX
 * @since 2021-06-22
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/liveagent")
@Api(value = "直播声聊代理商", tags = "直播声聊代理商接口")
public class LiveAgentController extends BladeController {

	private final ILiveAgentService liveAgentService;

	private final IBusinessService businessService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveAgent")
	public R<LiveAgent> detail(LiveAgent liveAgent) {
		LiveAgent detail = liveAgentService.getOne(Condition.getQueryWrapper(liveAgent));
		return R.data(detail);
	}

	/**
	 * 分页 代理商
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "直播声聊代理商列表", notes = "传入liveAgent")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "userId_equal", value = "代理商Id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "contactNumber", value = "联系电话", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "email", value = "邮箱", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "checkoutPeriod_equal", value = "结算类型", paramType = "query", dataType = "string"),
	})
	public R<IPage<LiveAgent>> list(@ApiIgnore @RequestParam Map<String, Object> liveAgent, Query query) {
		IPage<LiveAgent> pages = liveAgentService.page(Condition.getPage(query), Condition.getQueryWrapper(liveAgent, LiveAgent.class).lambda().orderByDesc(LiveAgent::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 代理商
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveAgent")
	public R<IPage<LiveAgentVO>> page(LiveAgentVO liveAgent, Query query) {
		IPage<LiveAgentVO> pages = liveAgentService.selectLiveAgentPage(Condition.getPage(query), liveAgent);
		return R.data(pages);
	}

	/**
	 * 新增 代理商
	 */
    @ApiLog("新增 直播声聊代理商")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveAgent")
	public R save(@Valid @RequestBody LiveAgent liveAgent) {
		return R.status(liveAgentService.save(liveAgent));
	}

	/**
	 * 修改 直播声聊代理商
	 */
    @ApiLog("修改 直播声聊代理商")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveAgent")
	public R update(@Valid @RequestBody LiveAgent liveAgent) {
		return R.status(liveAgentService.updateById(liveAgent));
	}

	/**
	 * 新增或修改 直播声聊代理商
	 */
    @ApiLog("新增或修改 直播声聊代理商")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改 直播声聊代理商", notes = "传入liveAgent")
	public R submit(@Valid @RequestBody LiveAgent liveAgent) {
		return liveAgentService.submitLiveAgent(liveAgent);
	}


	/**
	 * 删除 直播声聊代理商
	 */
    @ApiLog("删除 直播声聊代理商")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveAgentService.removeByIds(Func.toLongList(ids)));
	}


}
