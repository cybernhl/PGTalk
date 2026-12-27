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
import org.springblade.im.user.dto.UserBankCardDTO;
import org.springblade.im.user.entity.UserBankCard;
import org.springblade.im.service.IUserBankCardService;
import org.springblade.im.user.vo.UserBankCardVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 银行卡记录 控制器
 *
 * @author BladeX
 * @since 2020-11-02
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/userbankcard")
@Api(value = "银行卡记录", tags = "银行卡记录接口")
public class UserBankCardController extends BladeController {

	private final IUserBankCardService userBankCardService;

	/**
	 * 银行卡详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入userBankCard")
	public R<UserBankCard> detail(UserBankCard userBankCard) {
		UserBankCard detail = userBankCardService.getOne(Condition.getQueryWrapper(userBankCard));
		return R.data(detail);
	}

	/**
	 * 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入userBankCard")
	public R<IPage<UserBankCard>> list(UserBankCard userBankCard, Query query) {
		IPage<UserBankCard> pages = userBankCardService.page(Condition.getPage(query), Condition.getQueryWrapper(userBankCard));
		return R.data(pages);
	}

	/**
	 * 银行卡列表
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "银行卡列表", notes = "传入userBankCard")
	public R<IPage<UserBankCardVO>> page(UserBankCardDTO userBankCard, Query query) {
		IPage<UserBankCardVO> pages = userBankCardService.selectUserBankCardPage(Condition.getPage(query), userBankCard);
		return R.data(pages);
	}

	/**
	 * 新增
	 */
    @ApiLog("新增 银行卡")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增银行卡", notes = "传入userBankCard")
	public R save(@Valid @RequestBody UserBankCard userBankCard) {
		return R.status(userBankCardService.save(userBankCard));
	}

	/**
	 * 修改
	 */
    @ApiLog("修改 银行卡")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改银行卡", notes = "传入userBankCard")
	public R update(@Valid @RequestBody UserBankCard userBankCard) {
		return R.status(userBankCardService.updateById(userBankCard));
	}

	/**
	 * 新增或修改
	 */
    @ApiLog("审核 银行卡")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "审核 银行卡", notes = "传入userBankCard")
	public R submit(@Valid @RequestBody UserBankCard userBankCard) {
		return userBankCardService.review(userBankCard);
	}


	/**
	 * 删除
	 */
    @ApiLog("删除 银行卡")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除银行卡", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(userBankCardService.removeByIds(Func.toLongList(ids)));
	}


}
