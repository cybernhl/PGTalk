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
import com.google.common.collect.Maps;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.AllArgsConstructor;
import org.springblade.common.constant.ParamConstant;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.http.util.HttpUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.Activity;
import org.springblade.im.activity.entity.ActivityTime;
import org.springblade.im.service.IActivityService;
import org.springblade.im.service.IActivityTimeService;
import org.springblade.im.activity.vo.ActivityTimeVO;
import org.springblade.system.feign.ISysClient;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 活动时间 控制器
 *
 * @author BladeX
 * @since 2020-04-27
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/activitytime")
@Api(value = "活动时间", tags = "活动时间接口")
public class ActivityTimeController extends BladeController {

	private IActivityTimeService activityTimeService;

	private IActivityService activityService;

	private ISysClient sysClient;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入activityTime")
	public R<ActivityTime> detail(ActivityTime activityTime) {
		ActivityTime detail = activityTimeService.getOne(Condition.getQueryWrapper(activityTime));
		return R.data(detail);
	}

	/**
	 * 分页 活动时间
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入activityTime")
	public R<IPage<ActivityTime>> list(ActivityTime activityTime, Query query) {
		IPage<ActivityTime> pages = activityTimeService.page(Condition.getPage(query), Condition.getQueryWrapper(activityTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 活动时间
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入activityTime")
	public R<IPage<ActivityTimeVO>> page(ActivityTimeVO activityTime, Query query) {
		IPage<ActivityTimeVO> pages = activityTimeService.selectActivityTimePage(Condition.getPage(query), activityTime);
		return R.data(pages);
	}

	/**
	 * 新增 活动时间
	 */
	@ApiLog("新增 活动时间")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入activityTime")
	public R save(@Valid @RequestBody ActivityTime activityTime) {
		return R.status(activityTimeService.save(activityTime));
	}

	/**
	 * 修改 活动时间
	 */
	@ApiLog("修改 活动时间")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入activityTime")
	public R update(@Valid @RequestBody ActivityTime activityTime) {
		return R.status(activityTimeService.updateById(activityTime));
	}

	/**
	 * 新增或修改 活动时间
	 */
	@ApiLog("新增或修改 活动时间")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入activityTime")
	public R submit(@Valid @RequestBody ActivityTime activityTime) {
		return R.status(activityTimeService.saveOrUpdate(activityTime));
	}


	/**
	 * 删除 活动时间
	 */
	@ApiLog("删除 活动时间")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		List<Long> idList = Func.toLongList(ids);
		deleteJob(idList);
		return R.status(activityTimeService.removeByIds(idList));
	}

	/**
	 * 删除定时任务
	 *
	 * @author Tyd
	 * @date 2020/5/8 9:59
	 */
	private void deleteJob(List<Long> idList) {

		for (Long activityTimeId : idList) {

			ActivityTime service = activityTimeService.getById(activityTimeId);

			R<String> paramValue = sysClient.getParamValue(ParamConstant.JOB_TASK_URL);

			if (paramValue.isSuccess()) {

				String url = paramValue.getData().concat("/delete");

				Activity activity = activityService.getById(service.getActivityId());

				StringBuilder stringBuilder = new StringBuilder();
				stringBuilder.append(service.getActivityId());
				stringBuilder.append("_");
				stringBuilder.append(activityTimeId);
				stringBuilder.append("_");
				stringBuilder.append(DateUtil.formatDateTime(activity.getStartTime()));
				stringBuilder.append("_");
				stringBuilder.append(DateUtil.formatDateTime(activity.getEndTime()));

				Map<String, Object> params = Maps.newHashMap();
				params.put("executorHandler", "activityPushJobHandler");
				params.put("executorParam", stringBuilder.toString());
				HttpUtil.get(url, params);
			}
		}
	}
}
