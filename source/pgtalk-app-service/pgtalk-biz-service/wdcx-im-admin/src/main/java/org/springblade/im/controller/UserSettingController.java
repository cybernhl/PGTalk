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
import org.springblade.im.user.entity.UserSetting;
import org.springblade.im.user.vo.UserSettingVO;
import org.springblade.im.service.IUserSettingService;
import org.springblade.core.boot.ctrl.BladeController;

/**
 * 用户设置扩展 控制器
 *
 * @author BladeX
 * @since 2020-07-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/usersetting")
@Api(value = "用户设置扩展", tags = "用户设置扩展接口")
public class UserSettingController extends BladeController {

	private final IUserSettingService userSettingService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入userSetting")
	public R<UserSetting> detail(UserSetting userSetting) {
		UserSetting detail = userSettingService.getOne(Condition.getQueryWrapper(userSetting));
		return R.data(detail);
	}

	/**
	 * 分页 用户设置扩展
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入userSetting")
	public R<IPage<UserSetting>> list(UserSetting userSetting, Query query) {
		IPage<UserSetting> pages = userSettingService.page(Condition.getPage(query), Condition.getQueryWrapper(userSetting));
		return R.data(pages);
	}

	/**
	 * 自定义分页 用户设置扩展
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入userSetting")
	public R<IPage<UserSettingVO>> page(UserSettingVO userSetting, Query query) {
		IPage<UserSettingVO> pages = userSettingService.selectUserSettingPage(Condition.getPage(query), userSetting);
		return R.data(pages);
	}

	/**
	 * 新增 用户设置扩展
	 */
    @ApiLog("新增 用户设置扩展")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入userSetting")
	public R save(@Valid @RequestBody UserSetting userSetting) {
		return R.status(userSettingService.save(userSetting));
	}

	/**
	 * 修改 用户设置扩展
	 */
    @ApiLog("修改 用户设置扩展")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入userSetting")
	public R update(@Valid @RequestBody UserSetting userSetting) {
		return R.status(userSettingService.updateById(userSetting));
	}

	/**
	 * 新增或修改 用户设置扩展
	 */
    @ApiLog("新增或修改 用户设置扩展")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入userSetting")
	public R submit(@Valid @RequestBody UserSetting userSetting) {
		return R.status(userSettingService.saveOrUpdate(userSetting));
	}


	/**
	 * 删除 用户设置扩展
	 */
    @ApiLog("删除 用户设置扩展")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(userSettingService.removeByIds(Func.toLongList(ids)));
	}


}
