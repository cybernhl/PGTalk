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
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.finance.dto.ConsumerDiscountActivityDTO;
import org.springblade.im.finance.entity.ConsumerDiscountActivity;
import org.springblade.im.service.IConsumerDiscountActivityService;
import org.springblade.im.finance.vo.ConsumerDiscountActivityVO;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.Map;

/**
 * 消费优惠活动 控制器
 *
 * @author BladeX
 * @since 2020-12-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/complaintdiscountactivity")
@Api(value = "消费优惠活动", tags = "消费优惠活动接口")
public class ConsumerDiscountActivityController extends BladeController {

	private final IConsumerDiscountActivityService complaintDiscountActivityService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入id")
	public R<ConsumerDiscountActivityVO> detail(ConsumerDiscountActivity complaintDiscountActivity) {
		return complaintDiscountActivityService.detail(complaintDiscountActivity);
	}

	/**
	 * 分页 消费优惠活动
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "消费优惠活动列表", notes = "传入complaintDiscountActivity")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "activityName_like", value = "活动名称", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status_equal", value = "状态", paramType = "query", dataType = "integer"),
		@ApiImplicitParam(name = "createTime_gt", value = "开始时间", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "createTime_lt", value = "结束时间", paramType = "query", dataType = "long"),
	})
	public R<IPage<ConsumerDiscountActivity>> list(@ApiIgnore @RequestParam Map<String, Object> complaintDiscountActivity, Query query) {
		IPage<ConsumerDiscountActivity> pages = complaintDiscountActivityService.page(Condition.getPage(query), Condition.getQueryWrapper(complaintDiscountActivity, ConsumerDiscountActivity.class).lambda().orderByDesc(ConsumerDiscountActivity::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 消费优惠活动
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入complaintDiscountActivity")
	public R<IPage<ConsumerDiscountActivityVO>> page(ConsumerDiscountActivityVO complaintDiscountActivity, Query query) {
		IPage<ConsumerDiscountActivityVO> pages = complaintDiscountActivityService.selectConsumerDiscountActivityPage(Condition.getPage(query), complaintDiscountActivity);
		return R.data(pages);
	}

	/**
	 * 新增 消费优惠活动
	 */
    @ApiLog("新增 消费优惠活动")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入complaintDiscountActivity")
	public R save(@Valid @RequestBody ConsumerDiscountActivity complaintDiscountActivity) {
		return R.status(complaintDiscountActivityService.save(complaintDiscountActivity));
	}

	/**
	 * 修改 消费优惠活动
	 */
    @ApiLog("启用/停用 消费优惠活动")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "启用/停用 消费优惠活动", notes = "传入 id, status")
	public R update(@Valid @RequestBody ConsumerDiscountActivity complaintDiscountActivity) {
		complaintDiscountActivity.setOperator(AuthUtil.getUserName());
		return R.status(complaintDiscountActivityService.updateById(complaintDiscountActivity));
	}

	/**
	 * 新增或修改 消费优惠活动
	 */
    @ApiLog("新增或修改 消费优惠活动")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入complaintDiscountActivity")
	public R submit(@Valid @RequestBody ConsumerDiscountActivityDTO complaintDiscountActivity) {
		complaintDiscountActivity.setOperator(AuthUtil.getUserName());
		return complaintDiscountActivityService.submit(complaintDiscountActivity);
	}


	/**
	 * 删除 消费优惠活动
	 */
    @ApiLog("删除 消费优惠活动")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(complaintDiscountActivityService.removeByIds(Func.toLongList(ids)));
	}

	/**
	 * 活动入口配置
	 */
	@PostMapping("/main")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "活动入口配置")
	public R main() {
		return complaintDiscountActivityService.consumerDiscountActivityEnableList();
	}

	/**
	 * 活动入口
	 */
	@ApiLog("修改 消费优惠活动入口配置")
	@PostMapping("/updateEnable")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "修改 消费优惠活动入口配置")
	public R main(String key, String value) {
		return complaintDiscountActivityService.updateConsumerDiscountActivityEnable(key, value);
	}
}
