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
import org.springblade.common.enums.IsEnable;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.finance.entity.BusinessPtActivity;
import org.springblade.im.finance.vo.BusinessPtActivityVO;
import org.springblade.im.service.IBusinessPtActivityService;
import org.springblade.im.service.IBusinessService;
import org.springblade.im.user.entity.Business;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * PT活动 控制器
 *
 * @author BladeX
 * @since 2021-09-02
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/businessptactivity")
@Api(value = "PT活动", tags = "PT活动接口")
public class BusinessPtActivityController extends BladeController {

	private final IBusinessPtActivityService businessPtActivityService;

	private final IBusinessService businessService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入businessPtActivity")
	public R<BusinessPtActivity> detail(BusinessPtActivity businessPtActivity) {
		BusinessPtActivity detail = businessPtActivityService.getOne(Condition.getQueryWrapper(businessPtActivity));
		return R.data(detail);
	}

	/**
	 * 分页 PT活动
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入businessPtActivity")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "participant_like", value = "店家ID", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "activityName_like", value = "活动名称", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status_equal", value = "状态", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "createTime_gt", value = "开始时间", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "createTime_lt", value = "结束时间", paramType = "query", dataType = "long"),
	})
	public R<IPage<BusinessPtActivity>> list(@ApiIgnore @RequestParam Map<String, Object> businessPtActivity, Query query) {
		IPage<BusinessPtActivity> pages = businessPtActivityService.page(Condition.getPage(query), Condition.getQueryWrapper(businessPtActivity, BusinessPtActivity.class).lambda().orderByDesc(BusinessPtActivity::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 PT活动
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入businessPtActivity")
	public R<IPage<BusinessPtActivityVO>> page(BusinessPtActivityVO businessPtActivity, Query query) {
		IPage<BusinessPtActivityVO> pages = businessPtActivityService.selectBusinessPtActivityPage(Condition.getPage(query), businessPtActivity);
		return R.data(pages);
	}

	/**
	 * 新增 PT活动
	 */
    @ApiLog("新增 PT活动")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入businessPtActivity")
	public R save(@Valid @RequestBody BusinessPtActivity businessPtActivity) {
		R checkProportion = checkProportion(businessPtActivity.getPtProportion());
		if (!checkProportion.isSuccess()) {
			return checkProportion;
		}
		R checkParticipant = checkParticipant(businessPtActivity.getParticipant());
		if (!checkParticipant.isSuccess()) {
			return checkParticipant;
		}
		return R.status(businessPtActivityService.save(businessPtActivity));
	}

	/**
	 * 修改 PT活动
	 */
    @ApiLog("修改 PT活动")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入businessPtActivity")
	public R update(@Valid @RequestBody BusinessPtActivity businessPtActivity) {
		R checkProportion = checkProportion(businessPtActivity.getPtProportion());
		if (!checkProportion.isSuccess()) {
			return checkProportion;
		}
		R checkParticipant = checkParticipant(businessPtActivity.getParticipant());
		if (!checkParticipant.isSuccess()) {
			return checkParticipant;
		}
		return R.status(businessPtActivityService.updateById(businessPtActivity));
	}

	/**
	 * 新增或修改 PT活动
	 */
    @ApiLog("新增或修改 PT活动")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入businessPtActivity")
	public R submit(@Valid @RequestBody BusinessPtActivity businessPtActivity) {
		R checkProportion = checkProportion(businessPtActivity.getPtProportion());
		if (!checkProportion.isSuccess()) {
			return checkProportion;
		}
		R checkParticipant = checkParticipant(businessPtActivity.getParticipant());
		if (!checkParticipant.isSuccess()) {
			return checkParticipant;
		}
		return R.status(businessPtActivityService.saveOrUpdate(businessPtActivity));
	}


	/**
	 * 删除 PT活动
	 */
    @ApiLog("删除 PT活动")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(businessPtActivityService.removeByIds(Func.toLongList(ids)));
	}

	private R checkProportion (Integer ptProportion) {
		if (ptProportion != null && (ptProportion < 0 || ptProportion > 100)) {
			return R.fail("PT比例配置錯誤");
		}
		return R.success("");
	}

	public R checkParticipant(String participant) {
		List<Long> userIds = Func.toLongList(participant);
		List<Long> list = businessService.lambdaQuery().in(Business::getUserId, userIds).eq(Business::getStatus, IsEnable.enabled.getCode()).list().stream().map(Business::getUserId).collect(Collectors.toList());
		if (list.size() == 0) {
			return R.fail(participant + "此用戶ID非商家或非正確的用戶ID");
		}
		List<Long> doesNotExist = userIds.stream().filter(item -> !list.contains(item)).distinct().collect(Collectors.toList());
		if (doesNotExist.size() > 0) {
			return R.fail(Func.join(doesNotExist) + "此用戶ID非商家或非正確的用戶ID");
		}
		return R.status(true);
	}
}
