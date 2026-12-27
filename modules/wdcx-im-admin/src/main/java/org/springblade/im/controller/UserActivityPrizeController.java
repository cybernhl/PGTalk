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
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.UserActivityPrize;
import org.springblade.im.service.IUserActivityPrizeService;
import org.springblade.im.activity.vo.UserActivityPrizeVO;
import org.springblade.im.wrapper.UserActivityPrizeWrapper;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 用户奖品记录 控制器
 *
 * @author BladeX
 * @since 2020-04-27
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/useractivityprize")
@Api(value = "用户奖品记录", tags = "用户奖品记录接口")
public class UserActivityPrizeController extends BladeController {

	private IUserActivityPrizeService userActivityPrizeService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入userActivityPrize")
	public R<UserActivityPrizeVO> detail(UserActivityPrize userActivityPrize) {
		UserActivityPrize detail = userActivityPrizeService.getOne(Condition.getQueryWrapper(userActivityPrize));
		return R.data(UserActivityPrizeWrapper.build().entityVO(detail));
	}

	/**
	 * 分页 用户奖品记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入userActivityPrize")
	public R<IPage<UserActivityPrizeVO>> list(UserActivityPrize userActivityPrize, Query query) {
		IPage<UserActivityPrize> pages = userActivityPrizeService.page(Condition.getPage(query), Condition.getQueryWrapper(userActivityPrize));
		return R.data(UserActivityPrizeWrapper.build().pageVO(pages));
	}


	/**
	 * 自定义分页 用户奖品记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "用戶獎品管理列表", notes = "传入userActivityPrize")
	public R<IPage<UserActivityPrizeVO>> page(UserActivityPrizeVO userActivityPrize, Query query) {
		IPage<UserActivityPrizeVO> pages = userActivityPrizeService.selectUserActivityPrizePage(Condition.getPage(query), userActivityPrize);
		return R.data(pages);
	}

	/**
	 * 新增 用户奖品记录
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入userActivityPrize")
	public R save(@Valid @RequestBody UserActivityPrize userActivityPrize) {
		return R.status(userActivityPrizeService.save(userActivityPrize));
	}

	/**
	 * 修改 用户奖品记录
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入userActivityPrize")
	public R update(@Valid @RequestBody UserActivityPrize userActivityPrize) {
		return R.status(userActivityPrizeService.updateById(userActivityPrize));
	}

	/**
	 * 新增或修改 用户奖品记录
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入userActivityPrize")
	public R submit(@Valid @RequestBody UserActivityPrize userActivityPrize) {
		return R.status(userActivityPrizeService.saveOrUpdate(userActivityPrize));
	}


	/**
	 * 删除 用户奖品记录
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(userActivityPrizeService.removeByIds(Func.toLongList(ids)));
	}


}
