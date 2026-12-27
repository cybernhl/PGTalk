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

import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.tool.api.R;
import org.springblade.im.model.vo.IndexStatisticsVO;
import org.springblade.im.service.StatisticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.ExecutionException;

/**
 * 活动 控制器
 *
 * @author BladeX
 * @since 2020-04-27
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/statistics")
@Api(value = "首页统计", tags = "首页统计接口")
public class StatisticsController extends BladeController {

	private StatisticsService statisticsService;

	/**
	 * 详情
	 */
	@GetMapping("/statistics")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "统计")
	public R<IndexStatisticsVO> statistics() throws ExecutionException, InterruptedException {
		return R.data(statisticsService.statistics());
	}

}
