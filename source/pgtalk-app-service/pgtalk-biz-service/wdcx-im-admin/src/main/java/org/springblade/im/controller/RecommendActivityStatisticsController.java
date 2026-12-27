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
import org.springblade.im.activity.dto.RecommendActivityStatisticsDTO;
import org.springblade.im.activity.entity.RecommendActivityStatistics;
import org.springblade.im.service.IRecommendActivityStatisticsService;
import org.springblade.im.activity.vo.RecommendActivityStatisticsVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 推荐活动統計 控制器
 *
 * @author BladeX
 * @since 2020-10-21
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/recommendactivitystatistics")
@Api(value = "推荐活动統計", tags = "推荐活动統計接口")
public class RecommendActivityStatisticsController extends BladeController {

	private final IRecommendActivityStatisticsService recommendActivityStatisticsService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入recommendActivityStatistics")
	public R<RecommendActivityStatistics> detail(RecommendActivityStatistics recommendActivityStatistics) {
		RecommendActivityStatistics detail = recommendActivityStatisticsService.getOne(Condition.getQueryWrapper(recommendActivityStatistics));
		return R.data(detail);
	}

	/**
	 * 分页 推荐活动統計
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入recommendActivityStatistics")
	public R<IPage<RecommendActivityStatistics>> list(RecommendActivityStatistics recommendActivityStatistics, Query query) {
		IPage<RecommendActivityStatistics> pages = recommendActivityStatisticsService.page(Condition.getPage(query), Condition.getQueryWrapper(recommendActivityStatistics));
		return R.data(pages);
	}

	/**
	 * 自定义分页 推荐活动統計
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入recommendActivityStatistics")
	public R<IPage<RecommendActivityStatisticsVO>> page(RecommendActivityStatisticsDTO recommendActivityStatistics, Query query) {
		IPage<RecommendActivityStatisticsVO> pages = recommendActivityStatisticsService.selectRecommendActivityStatisticsPage(Condition.getPage(query), recommendActivityStatistics);
		return R.data(pages);
	}

	/**
	 * 新增 推荐活动統計
	 */
    @ApiLog("新增 推荐活动統計")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入recommendActivityStatistics")
	public R save(@Valid @RequestBody RecommendActivityStatistics recommendActivityStatistics) {
		return R.status(recommendActivityStatisticsService.save(recommendActivityStatistics));
	}

	/**
	 * 修改 推荐活动統計
	 */
    @ApiLog("修改 推荐活动統計")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入recommendActivityStatistics")
	public R update(@Valid @RequestBody RecommendActivityStatistics recommendActivityStatistics) {
		return R.status(recommendActivityStatisticsService.updateById(recommendActivityStatistics));
	}

	/**
	 * 新增或修改 推荐活动統計
	 */
    @ApiLog("新增或修改 推荐活动統計")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入recommendActivityStatistics")
	public R submit(@Valid @RequestBody RecommendActivityStatistics recommendActivityStatistics) {
		return R.status(recommendActivityStatisticsService.saveOrUpdate(recommendActivityStatistics));
	}


	/**
	 * 删除 推荐活动統計
	 */
    @ApiLog("删除 推荐活动統計")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(recommendActivityStatisticsService.removeByIds(Func.toLongList(ids)));
	}


}
