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
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.RecommendActivity;
import org.springblade.im.service.IRecommendActivityService;
import org.springblade.im.activity.vo.RecommendActivityVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 推荐活动 控制器
 *
 * @author BladeX
 * @since 2020-10-21
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/recommendactivity")
@Api(value = "推荐活动", tags = "推荐活动接口")
public class RecommendActivityController extends BladeController {

	private final IRecommendActivityService recommendActivityService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入recommendActivity")
	public R<RecommendActivity> detail(RecommendActivity recommendActivity) {
		RecommendActivity detail = recommendActivityService.getOne(Condition.getQueryWrapper(recommendActivity));
		return R.data(detail);
	}

	/**
	 * 分页 推荐活动
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入recommendActivity")
	public R<IPage<RecommendActivity>> list(RecommendActivity recommendActivity, Query query) {
		IPage<RecommendActivity> pages = recommendActivityService.page(Condition.getPage(query), Condition.getQueryWrapper(recommendActivity));
		return R.data(pages);
	}

	/**
	 * 自定义分页 推荐活动
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "推荐活动", notes = "传入recommendActivity")
	public R<IPage<RecommendActivityVO>> page(RecommendActivity recommendActivity, Query query) {
		IPage<RecommendActivityVO> pages = recommendActivityService.selectRecommendActivityPage(Condition.getPage(query), recommendActivity);
		return R.data(pages);
	}

	/**
	 * 新增 推荐活动
	 */
    @ApiLog("新增 推荐活动")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入recommendActivity")
	public R save(@Valid @RequestBody RecommendActivity recommendActivity) {
    	recommendActivity.setOperator(AuthUtil.getUserName());
		return R.status(recommendActivityService.save(recommendActivity));
	}

	/**
	 * 修改 推荐活动
	 */
    @ApiLog("修改 推荐活动")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入recommendActivity")
	public R update(@Valid @RequestBody RecommendActivity recommendActivity) {
		recommendActivity.setOperator(AuthUtil.getUserName());
		return R.status(recommendActivityService.updateById(recommendActivity));
	}

	/**
	 * 新增或修改 推荐活动
	 */
    @ApiLog("新增或修改 推荐活动")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入recommendActivity")
	public R submit(@Valid @RequestBody RecommendActivity recommendActivity) {
		recommendActivity.setOperator(AuthUtil.getUserName());
		return R.status(recommendActivityService.saveOrUpdate(recommendActivity));
	}

	/**
	 * 删除 推荐活动
	 */
    @ApiLog("删除 推荐活动")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(recommendActivityService.removeByIds(Func.toLongList(ids)));
	}

}
