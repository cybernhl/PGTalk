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

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.TalkMoneyActivity;
import org.springblade.im.service.ITalkMoneyActivityService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * TalkMoney活动 控制器
 *
 * @author BladeX
 * @since 2021-05-07
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/talkmoneyactivity")
@Api(value = "TalkMoney活动", tags = "TalkMoney活动接口")
public class TalkMoneyActivityController extends BladeController {

	private final ITalkMoneyActivityService talkMoneyActivityService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入talkMoneyActivity")
	public R<TalkMoneyActivity> detail(TalkMoneyActivity talkMoneyActivity) {
		TalkMoneyActivity detail = talkMoneyActivityService.getOne(Condition.getQueryWrapper(talkMoneyActivity));
		return R.data(detail);
	}

	/**
	 * 分页 TalkMoney活动
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "TalkMoney活动")
	public R<List<TalkMoneyActivity>> list() {
		return R.data(talkMoneyActivityService.list());
	}


	/**
	 * 新增 TalkMoney活动
	 */
    @ApiLog("新增 TalkMoney活动")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入talkMoneyActivity")
	public R save(@Valid @RequestBody TalkMoneyActivity talkMoneyActivity) {
		return R.status(talkMoneyActivityService.save(talkMoneyActivity));
	}

	/**
	 * 修改 TalkMoney活动
	 */
    @ApiLog("修改 TalkMoney活动")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入talkMoneyActivity")
	public R update(@Valid @RequestBody TalkMoneyActivity talkMoneyActivity) {
		return R.status(talkMoneyActivityService.updateById(talkMoneyActivity));
	}

	/**
	 * 新增或修改 TalkMoney活动
	 */
    @ApiLog("新增或修改 TalkMoney活动")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入talkMoneyActivity")
	public R submit(@Valid @RequestBody TalkMoneyActivity talkMoneyActivity) {
		return R.status(talkMoneyActivityService.saveOrUpdate(talkMoneyActivity));
	}


	/**
	 * 删除 TalkMoney活动
	 */
    @ApiLog("删除 TalkMoney活动")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(talkMoneyActivityService.removeByIds(Func.toLongList(ids)));
	}


}
