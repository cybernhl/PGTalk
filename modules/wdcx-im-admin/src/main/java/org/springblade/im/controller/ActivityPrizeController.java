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
import org.springblade.im.activity.entity.ActivityPrize;
import org.springblade.im.service.IActivityPrizeService;
import org.springblade.im.activity.vo.ActivityPrizeVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 活动奖品 控制器
 *
 * @author BladeX
 * @since 2020-04-27
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/activityprize")
@Api(value = "活动奖品", tags = "活动奖品接口")
public class ActivityPrizeController extends BladeController {

	private IActivityPrizeService activityPrizeService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入activityPrize")
	public R<ActivityPrize> detail(ActivityPrize activityPrize) {
		ActivityPrize detail = activityPrizeService.getOne(Condition.getQueryWrapper(activityPrize));
		return R.data(detail);
	}

	/**
	 * 分页 活动奖品
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入activityPrize")
	public R<IPage<ActivityPrize>> list(ActivityPrize activityPrize, Query query) {
		IPage<ActivityPrize> pages = activityPrizeService.page(Condition.getPage(query), Condition.getQueryWrapper(activityPrize));
		return R.data(pages);
	}

	/**
	 * 自定义分页 活动奖品
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入activityPrize")
	public R<IPage<ActivityPrizeVO>> page(ActivityPrizeVO activityPrize, Query query) {
		IPage<ActivityPrizeVO> pages = activityPrizeService.selectActivityPrizePage(Condition.getPage(query), activityPrize);
		return R.data(pages);
	}

	/**
	 * 新增 活动奖品
	 */
	@ApiLog("新增 活动奖品")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入activityPrize")
	public R save(@Valid @RequestBody ActivityPrize activityPrize) {
		return R.status(activityPrizeService.save(activityPrize));
	}

	/**
	 * 修改 活动奖品
	 */
	@ApiLog("修改 活动奖品")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入activityPrize")
	public R update(@Valid @RequestBody ActivityPrize activityPrize) {
		return R.status(activityPrizeService.updateById(activityPrize));
	}

	/**
	 * 新增或修改 活动奖品
	 */
	@ApiLog("新增或修改 活动奖品")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入activityPrize")
	public R submit(@Valid @RequestBody ActivityPrize activityPrize) {
		return R.status(activityPrizeService.saveOrUpdate(activityPrize));
	}

	/**
	 * 删除 活动奖品
	 */
	@ApiLog("删除 活动奖品")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(activityPrizeService.removeByIds(Func.toLongList(ids)));
	}

}
