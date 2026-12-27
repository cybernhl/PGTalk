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
import org.springblade.im.activity.entity.TalkMoneyActivityRandomAward;
import org.springblade.im.activity.vo.TalkMoneyActivityRandomAwardVO;
import org.springblade.im.service.ITalkMoneyActivityRandomAwardService;
import org.springblade.core.boot.ctrl.BladeController;

/**
 * TalkMoney活动随机奖励 控制器
 *
 * @author BladeX
 * @since 2021-05-07
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/talkmoneyactivityrandomaward")
@Api(value = "TalkMoney活动随机奖励", tags = "TalkMoney活动随机奖励接口")
public class TalkMoneyActivityRandomAwardController extends BladeController {

	private final ITalkMoneyActivityRandomAwardService talkMoneyActivityRandomAwardService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入talkMoneyActivityRandomAward")
	public R<TalkMoneyActivityRandomAward> detail(TalkMoneyActivityRandomAward talkMoneyActivityRandomAward) {
		TalkMoneyActivityRandomAward detail = talkMoneyActivityRandomAwardService.getOne(Condition.getQueryWrapper(talkMoneyActivityRandomAward));
		return R.data(detail);
	}

	/**
	 * 分页 TalkMoney活动随机奖励
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入talkMoneyActivityRandomAward")
	public R<IPage<TalkMoneyActivityRandomAward>> list(TalkMoneyActivityRandomAward talkMoneyActivityRandomAward, Query query) {
		IPage<TalkMoneyActivityRandomAward> pages = talkMoneyActivityRandomAwardService.page(Condition.getPage(query), Condition.getQueryWrapper(talkMoneyActivityRandomAward));
		return R.data(pages);
	}

	/**
	 * 自定义分页 TalkMoney活动随机奖励
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入talkMoneyActivityRandomAward")
	public R<IPage<TalkMoneyActivityRandomAwardVO>> page(TalkMoneyActivityRandomAwardVO talkMoneyActivityRandomAward, Query query) {
		IPage<TalkMoneyActivityRandomAwardVO> pages = talkMoneyActivityRandomAwardService.selectTalkMoneyActivityRandomAwardPage(Condition.getPage(query), talkMoneyActivityRandomAward);
		return R.data(pages);
	}

	/**
	 * 新增 TalkMoney活动随机奖励
	 */
    @ApiLog("新增 TalkMoney活动随机奖励")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入talkMoneyActivityRandomAward")
	public R save(@Valid @RequestBody TalkMoneyActivityRandomAward talkMoneyActivityRandomAward) {
		return R.status(talkMoneyActivityRandomAwardService.save(talkMoneyActivityRandomAward));
	}

	/**
	 * 修改 TalkMoney活动随机奖励
	 */
    @ApiLog("修改 TalkMoney活动随机奖励")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入talkMoneyActivityRandomAward")
	public R update(@Valid @RequestBody TalkMoneyActivityRandomAward talkMoneyActivityRandomAward) {
		return R.status(talkMoneyActivityRandomAwardService.updateById(talkMoneyActivityRandomAward));
	}

	/**
	 * 新增或修改 TalkMoney活动随机奖励
	 */
    @ApiLog("新增或修改 TalkMoney活动随机奖励")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入talkMoneyActivityRandomAward")
	public R submit(@Valid @RequestBody TalkMoneyActivityRandomAward talkMoneyActivityRandomAward) {
		return R.status(talkMoneyActivityRandomAwardService.saveOrUpdate(talkMoneyActivityRandomAward));
	}


	/**
	 * 删除 TalkMoney活动随机奖励
	 */
    @ApiLog("删除 TalkMoney活动随机奖励")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(talkMoneyActivityRandomAwardService.removeByIds(Func.toLongList(ids)));
	}


}
