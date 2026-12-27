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
import org.springblade.im.activity.entity.ActivityPrizeExchange;
import org.springblade.im.service.IActivityPrizeExchangeService;
import org.springblade.im.activity.vo.ActivityPrizeExchangeVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * 奖品管理 控制器
 *
 * @author BladeX
 * @since 2020-05-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/activityprizeexchange")
@Api(value = "奖品管理", tags = "奖品管理接口")
public class ActivityPrizeExchangeController extends BladeController {

	private IActivityPrizeExchangeService activityPrizeExchangeService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入id")
	public R<ActivityPrizeExchange> detail(ActivityPrizeExchange activityPrizeExchange) {
		ActivityPrizeExchange detail = activityPrizeExchangeService.getOne(Condition.getQueryWrapper(activityPrizeExchange));
		return R.data(detail);
	}

	/**
	 * 分页 奖品管理
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "奖品管理列表", notes = "传入activityPrizeExchange")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "prize_name", value = "獎品名稱", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status", value = "狀態", paramType = "query", dataType = "int"),
	})
	public R<IPage<ActivityPrizeExchange>> list(@RequestParam Map<String, Object> activityPrizeExchange, Query query) {
		IPage<ActivityPrizeExchange> pages = activityPrizeExchangeService.page(Condition.getPage(query), Condition.getQueryWrapper(activityPrizeExchange, ActivityPrizeExchange.class).lambda().orderByDesc(ActivityPrizeExchange::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 奖品管理
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入activityPrizeExchange")
	public R<IPage<ActivityPrizeExchangeVO>> page(ActivityPrizeExchangeVO activityPrizeExchange, Query query) {
		IPage<ActivityPrizeExchangeVO> pages = activityPrizeExchangeService.selectActivityPrizeExchangePage(Condition.getPage(query), activityPrizeExchange);
		return R.data(pages);
	}

	/**
	 * 新增 奖品管理
	 */
	@ApiLog("新增 奖品兑换")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入activityPrizeExchange")
	public R save(@Valid @RequestBody ActivityPrizeExchange activityPrizeExchange) {
		activityPrizeExchange.setOperator(AuthUtil.getUserName());
		return R.status(activityPrizeExchangeService.save(activityPrizeExchange));
	}

	/**
	 * 修改 奖品管理
	 */
	@ApiLog("修改 奖品兑换")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入activityPrizeExchange")
	public R update(@RequestBody ActivityPrizeExchange activityPrizeExchange) {
		activityPrizeExchange.setOperator(AuthUtil.getUserName());
		return R.status(activityPrizeExchangeService.updateById(activityPrizeExchange));
	}

	/**
	 * 新增或修改 奖品管理
	 */
	@ApiLog("新增或修改 奖品兑换")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改 奖品管理", notes = "传入activityPrizeExchange")
	public R submit(@Valid @RequestBody ActivityPrizeExchange activityPrizeExchange) {
		if (Func.isNull(activityPrizeExchange.getId()) || activityPrizeExchange.getId() == 0) {
			activityPrizeExchange.setRemainNum(activityPrizeExchange.getAmount());
		}
		activityPrizeExchange.setOperator(AuthUtil.getUserName());
		return R.status(activityPrizeExchangeService.saveOrUpdate(activityPrizeExchange));
	}


	/**
	 * 删除 奖品管理
	 */
	@ApiLog("删除 奖品兑换")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(activityPrizeExchangeService.removeByIds(Func.toLongList(ids)));
	}


}
