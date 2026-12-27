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

import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.user.entity.UserSmsRecord;
import org.springblade.im.user.vo.UserSmsRecordVO;
import org.springblade.im.service.IUserSmsRecordService;
import org.springblade.core.boot.ctrl.BladeController;

/**
 * 用户短信记录 控制器
 *
 * @author BladeX
 * @since 2021-07-03
 */
@RestController
@AllArgsConstructor
@RequestMapping("/usersmsrecord")
@Api(value = "用户短信记录", tags = "用户短信记录接口")
public class UserSmsRecordController extends BladeController {

	private final IUserSmsRecordService userSmsRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入userSmsRecord")
	public R<UserSmsRecord> detail(UserSmsRecord userSmsRecord) {
		UserSmsRecord detail = userSmsRecordService.getOne(Condition.getQueryWrapper(userSmsRecord));
		return R.data(detail);
	}

	/**
	 * 分页 用户短信记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入userSmsRecord")
	public R<IPage<UserSmsRecord>> list(UserSmsRecord userSmsRecord, Query query) {
		IPage<UserSmsRecord> pages = userSmsRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(userSmsRecord));
		return R.data(pages);
	}

	/**
	 * 自定义分页 用户短信记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入userSmsRecord")
	public R<IPage<UserSmsRecordVO>> page(UserSmsRecordVO userSmsRecord, Query query) {
		IPage<UserSmsRecordVO> pages = userSmsRecordService.selectUserSmsRecordPage(Condition.getPage(query), userSmsRecord);
		return R.data(pages);
	}

	/**
	 * 新增 用户短信记录
	 */
    @ApiLog("新增 用户短信记录")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入userSmsRecord")
	public R save(@Valid @RequestBody UserSmsRecord userSmsRecord) {
		return R.status(userSmsRecordService.save(userSmsRecord));
	}

	/**
	 * 修改 用户短信记录
	 */
    @ApiLog("修改 用户短信记录")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入userSmsRecord")
	public R update(@Valid @RequestBody UserSmsRecord userSmsRecord) {
		return R.status(userSmsRecordService.updateById(userSmsRecord));
	}

	/**
	 * 新增或修改 用户短信记录
	 */
    @ApiLog("新增或修改 用户短信记录")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入userSmsRecord")
	public R submit(@Valid @RequestBody UserSmsRecord userSmsRecord) {
		return R.status(userSmsRecordService.saveOrUpdate(userSmsRecord));
	}


	/**
	 * 删除 用户短信记录
	 */
    @ApiLog("删除 用户短信记录")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(userSmsRecordService.removeByIds(Func.toLongList(ids)));
	}


}
