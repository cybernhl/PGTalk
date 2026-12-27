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
import org.springblade.im.common.CountType;
import org.springblade.im.service.IUserStatisticsService;
import org.springblade.im.user.entity.UserStatistics;
import org.springblade.im.user.vo.UserStatisticsVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 用户登录统计 控制器
 *
 * @author BladeX
 * @since 2020-09-07
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/userlogincount")
@Api(value = "用户登录统计", tags = "用户登录统计接口")
public class UserLoginCountController extends BladeController {

	private final IUserStatisticsService userLoginCountService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入userLoginCount")
	public R<UserStatistics> detail(UserStatistics userLoginCount) {
		UserStatistics detail = userLoginCountService.getOne(Condition.getQueryWrapper(userLoginCount));
		return R.data(detail);
	}

	/**
	 * 分页 用户登录统计
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入userLoginCount")
	public R<IPage<UserStatistics>> list(UserStatistics userLoginCount, Query query) {
		IPage<UserStatistics> pages = userLoginCountService.page(Condition.getPage(query), Condition.getQueryWrapper(userLoginCount));
		return R.data(pages);
	}

	/**
	 * 自定义分页 用户登录统计
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入userLoginCount")
	public R<IPage<UserStatisticsVO>> page(UserStatisticsVO userLoginCount, Query query) {
		IPage<UserStatisticsVO> pages = userLoginCountService.selectUserLoginCountPage(Condition.getPage(query), userLoginCount);
		return R.data(pages);
	}

	/**
	 * 新增 用户登录统计
	 */
    @ApiLog("新增 用户登录统计")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入userLoginCount")
	public R save(@Valid @RequestBody UserStatistics userLoginCount) {
		return R.status(userLoginCountService.save(userLoginCount));
	}

	/**
	 * 修改 用户登录统计
	 */
    @ApiLog("修改 用户登录统计")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入userLoginCount")
	public R update(@Valid @RequestBody UserStatistics userLoginCount) {
		return R.status(userLoginCountService.updateById(userLoginCount));
	}

	/**
	 * 新增或修改 用户登录统计
	 */
    @ApiLog("新增或修改 用户登录统计")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入userLoginCount")
	public R submit(@Valid @RequestBody UserStatistics userLoginCount) {
		return R.status(userLoginCountService.saveOrUpdate(userLoginCount));
	}


	/**
	 * 删除 用户登录统计
	 */
    @ApiLog("删除 用户登录统计")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(userLoginCountService.removeByIds(Func.toLongList(ids)));
	}

	/**
	 * 按小时统计
	 */
	@GetMapping("/hourList")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "按小时统计")
	public R<List<UserStatisticsVO>> hourList() {
		return R.data(userLoginCountService.selectUserLoginCountByHour());
	}

	/**
	 * 按小时统计
	 */
	@GetMapping("/dayList")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "按天统计")
	public R<List<UserStatisticsVO>> dayList() {
		return R.data(userLoginCountService.selectUserLoginCountByDay(CountType.PER_DAY_LOGIN.getValue()));
	}
}
