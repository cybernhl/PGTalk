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
import org.springblade.im.live.dto.LiveUserDTO;
import org.springblade.im.live.entity.LiveUser;
import org.springblade.im.service.ILiveUserService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 主播 控制器
 *
 * @author BladeX
 * @since 2021-01-19
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/liveuser")
@Api(value = "主播", tags = "主播接口")
public class LiveUserController extends BladeController {

	private final ILiveUserService liveUserService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveUser")
	public R<LiveUser> detail(LiveUserDTO liveUser) {
		LiveUser detail = liveUserService.getLiveUserOne(liveUser);
		return R.data(detail);
	}

	/**
	 * 分页 主播
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入liveUser")
	public R<IPage<LiveUser>> list(LiveUserDTO liveUser, Query query) {
		IPage<LiveUser> pages = liveUserService.getLiveUserList(Condition.getPage(query), liveUser);
		return R.data(pages);
	}


	/**
	 * 新增 主播
	 */
	@ApiLog("新增 主播")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveUser")
	public R save(@Valid @RequestBody LiveUser liveUser) {
		return R.status(liveUserService.saveLiveUser(liveUser));
	}

	/**
	 * 修改 主播
	 */
	@ApiLog("修改 主播")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveUser")
	public R update(@Valid @RequestBody LiveUser liveUser) {
		return R.status(liveUserService.updateById(liveUser));
	}

	/**
	 * 审核成为主播申请
	 */
	@ApiLog("审核成为主播申请")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "审核成为主播申请", notes = "传入liveUser")
	public R submit(@Valid @RequestBody LiveUser liveUser) {
		return R.status(liveUserService.auditLiveUser(liveUser));
	}


	/**
	 * 删除 主播
	 */
	@ApiLog("删除 主播")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveUserService.removeByIds(Func.toLongList(ids)));
	}


	/**
	 * 查詢主播
	 */
	@ApiLog("查詢主播資料")
	@PostMapping("/getOneUser")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "獲取主播資料", notes = "anchorId")
	public R getOneLiveUser(@RequestParam Long anchorId) {
		LiveUser oneLiveUser = liveUserService.getOneLiveUser(anchorId);
		if (oneLiveUser == null){
			return R.fail("獲取失敗,請檢查ID是否正確");
		}
		return R.data(oneLiveUser);
	}
}
