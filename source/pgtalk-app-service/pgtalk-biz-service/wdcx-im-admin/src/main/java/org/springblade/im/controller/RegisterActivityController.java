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
import lombok.var;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.RegisterActivity;
import org.springblade.im.service.IRegisterActivityService;
import org.springblade.im.activity.vo.RegisterActivityVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * 注册活动 控制器
 *
 * @author BladeX
 * @since 2020-09-18
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/registeractivity")
@Api(value = "注册活动", tags = "注册活动接口")
public class RegisterActivityController extends BladeController {

	private final IRegisterActivityService registerActivityService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入registerActivity")
	public R<RegisterActivity> detail(RegisterActivity registerActivity) {
		RegisterActivity detail = registerActivityService.getOne(Condition.getQueryWrapper(registerActivity));
		return R.data(detail);
	}

	/**
	 * 分页 注册活动
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "注册活动列表", notes = "传入registerActivity")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "name_like", value = "活动名称", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "specificConditionsDesc_like", value = "用户ID", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status_equal", value = "状态", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "activityType_equal", value = "活动类型", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "createTime_dategt", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datelt", value = "结束时间", paramType = "query", dataType = "string"),
	})
	public R<IPage<RegisterActivity>> list(@RequestParam Map<String, Object> registerActivity, Query query) {
		IPage<RegisterActivity> pages = registerActivityService.page(Condition.getPage(query), Condition.getQueryWrapper(registerActivity, RegisterActivity.class).lambda().orderByDesc(RegisterActivity::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 注册活动
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入registerActivity")
	public R<IPage<RegisterActivityVO>> page(RegisterActivityVO registerActivity, Query query) {
		IPage<RegisterActivityVO> pages = registerActivityService.selectRegisterActivityPage(Condition.getPage(query), registerActivity);
		return R.data(pages);
	}

	/**
	 * 新增 注册活动
	 */
    @ApiLog("新增 注册活动")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入registerActivity")
	public R save(@Valid @RequestBody RegisterActivity registerActivity) {
		registerActivity.setOperator(AuthUtil.getUserName());
		return R.status(registerActivityService.save(registerActivity));
	}

	/**
	 * 修改 注册活动
	 */
    @ApiLog("修改 注册活动")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入registerActivity")
	public R update(@Valid @RequestBody RegisterActivity registerActivity) {
		registerActivity.setOperator(AuthUtil.getUserName());
		return R.status(registerActivityService.updateById(registerActivity));
	}

	/**
	 * 新增或修改 注册活动
	 */
    @ApiLog("新增或修改 注册活动")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入registerActivity")
	public R submit(@Valid @RequestBody RegisterActivity registerActivity) {
		registerActivity.setOperator(AuthUtil.getUserName());
		return R.status(registerActivityService.saveOrUpdate(registerActivity));
	}


	/**
	 * 删除 注册活动
	 */
    @ApiLog("删除 注册活动")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(registerActivityService.removeByIds(Func.toLongList(ids)));
	}

	/**
	 * 删除 注册活动
	 */
	@ApiLog("注册活动补偿")
	@PostMapping("/activityCompensation")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "注册活动补偿", notes = "传入userIds")
	public R activityCompensation(@RequestParam Long activityId, @ApiParam(value = "主键集合", required = true) @RequestParam String userIds) {
		return registerActivityService.activityCompensation(activityId, Func.toLongList(userIds));
	}
}
