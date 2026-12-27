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
import org.springblade.common.enums.IsEnable;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.ActivityDTO;
import org.springblade.im.activity.entity.Activity;
import org.springblade.im.service.IActivityService;
import org.springblade.im.activity.vo.ActivityVO;
import org.springblade.im.wrapper.ActivityWrapper;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 活动 控制器
 *
 * @author BladeX
 * @since 2020-04-27
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/activity")
@Api(value = "活动", tags = "活动接口")
public class ActivityController extends BladeController {

	private IActivityService activityService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "活動详情", notes = "传入activity")
	public R<ActivityVO> detail(Activity activity) {
		return activityService.detail(activity);
	}

	/**
	 * 分页 活动
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入activity")
	public R<IPage<ActivityVO>> list(Activity activity, Query query) {
		IPage<Activity> pages = activityService.page(Condition.getPage(query), Condition.getQueryWrapper(activity));
		return R.data(ActivityWrapper.build().pageVO(pages));
	}


	/**
	 * 自定义分页 活动
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "活動列表", notes = "传入activity")
	public R<IPage<ActivityVO>> page(ActivityDTO activity, Query query) {
		IPage<ActivityVO> pages = activityService.selectActivityPage(Condition.getPage(query), activity);
		return R.data(pages);
	}

	/**
	 * 新增 活动
	 */
	@ApiLog("新增 活动")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入activity")
	public R save(@Valid @RequestBody Activity activity) {
		activity.setOperator(AuthUtil.getUserName());
		return R.status(activityService.save(activity));
	}

	/**
	 * 修改 活动
	 */
	@ApiLog("修改 活动")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入activity")
	public R update(@Valid @RequestBody Activity activity) {
		activity.setOperator(AuthUtil.getUserName());
		if (IsEnable.enabled.getCode().equals(activity.getStatus())) {
			boolean checkExistOpenActivity = activityService.checkExistOpenActivity(activity.getId());
			if (checkExistOpenActivity) {
				return R.fail("無法同時開啟多個活動");
			}
		}
		return R.status(activityService.updateById(activity));
	}

	/**
	 * 新增或修改 活动
	 */
	@ApiLog("新增或修改 活动")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改 活动", notes = "传入activity")
	public R submit(@Valid @RequestBody ActivityDTO activity) {
		activity.setOperator(AuthUtil.getUserName());
		return activityService.submit(activity);
	}


	/**
	 * 删除 活动
	 */
	@ApiLog("删除 活动")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(activityService.removeByIds(Func.toLongList(ids)));
	}


}
