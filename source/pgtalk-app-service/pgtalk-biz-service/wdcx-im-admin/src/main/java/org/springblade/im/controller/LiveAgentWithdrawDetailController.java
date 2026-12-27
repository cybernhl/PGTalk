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
import org.springblade.im.live.entity.LiveAgentWithdrawDetail;
import org.springblade.im.live.vo.LiveAgentWithdrawDetailVO;
import org.springblade.im.service.ILiveAgentWithdrawDetailService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 直播声聊代理商提现明细 控制器
 *
 * @author BladeX
 * @since 2021-06-28
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/liveagentwithdrawdetail")
@Api(value = "直播声聊代理商提现明细", tags = "直播声聊代理商提现明细接口")
public class LiveAgentWithdrawDetailController extends BladeController {

	private final ILiveAgentWithdrawDetailService liveAgentWithdrawDetailService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveAgentWithdrawDetail")
	public R<LiveAgentWithdrawDetail> detail(LiveAgentWithdrawDetail liveAgentWithdrawDetail) {
		LiveAgentWithdrawDetail detail = liveAgentWithdrawDetailService.getOne(Condition.getQueryWrapper(liveAgentWithdrawDetail));
		return R.data(detail);
	}

	/**
	 * 分页 直播声聊代理商提现明细
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入liveAgentWithdrawDetail")
	public R<IPage<LiveAgentWithdrawDetail>> list(LiveAgentWithdrawDetail liveAgentWithdrawDetail, Query query) {
		IPage<LiveAgentWithdrawDetail> pages = liveAgentWithdrawDetailService.page(Condition.getPage(query), Condition.getQueryWrapper(liveAgentWithdrawDetail));
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播声聊代理商提现明细
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveAgentWithdrawDetail")
	public R<IPage<LiveAgentWithdrawDetailVO>> page(LiveAgentWithdrawDetailVO liveAgentWithdrawDetail, Query query) {
		IPage<LiveAgentWithdrawDetailVO> pages = liveAgentWithdrawDetailService.selectLiveAgentWithdrawDetailPage(Condition.getPage(query), liveAgentWithdrawDetail);
		return R.data(pages);
	}

	/**
	 * 新增 直播声聊代理商提现明细
	 */
    @ApiLog("新增 直播声聊代理商提现明细")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveAgentWithdrawDetail")
	public R save(@Valid @RequestBody LiveAgentWithdrawDetail liveAgentWithdrawDetail) {
		return R.status(liveAgentWithdrawDetailService.save(liveAgentWithdrawDetail));
	}

	/**
	 * 修改 直播声聊代理商提现明细
	 */
    @ApiLog("修改 直播声聊代理商提现明细")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveAgentWithdrawDetail")
	public R update(@Valid @RequestBody LiveAgentWithdrawDetail liveAgentWithdrawDetail) {
		return R.status(liveAgentWithdrawDetailService.updateById(liveAgentWithdrawDetail));
	}

	/**
	 * 新增或修改 直播声聊代理商提现明细
	 */
    @ApiLog("新增或修改 直播声聊代理商提现明细")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveAgentWithdrawDetail")
	public R submit(@Valid @RequestBody LiveAgentWithdrawDetail liveAgentWithdrawDetail) {
		return R.status(liveAgentWithdrawDetailService.saveOrUpdate(liveAgentWithdrawDetail));
	}


	/**
	 * 删除 直播声聊代理商提现明细
	 */
    @ApiLog("删除 直播声聊代理商提现明细")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveAgentWithdrawDetailService.removeByIds(Func.toLongList(ids)));
	}


}
