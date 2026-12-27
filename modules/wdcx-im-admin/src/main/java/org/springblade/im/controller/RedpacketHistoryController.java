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

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import lombok.AllArgsConstructor;
import javax.validation.Valid;

import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.finance.entity.RedpacketHistory;
import org.springblade.im.finance.vo.RedpacketHistoryVO;
import org.springblade.im.service.IRedpacketHistoryService;
import org.springblade.core.boot.ctrl.BladeController;

/**
 * 领红包记录 控制器
 *
 * @author BladeX
 * @since 2020-07-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/redpackethistory")
@Api(value = "领红包记录", tags = "领红包记录接口")
public class RedpacketHistoryController extends BladeController {

	private final IRedpacketHistoryService redpacketHistoryService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入redpacketHistory")
	public R<RedpacketHistory> detail(RedpacketHistory redpacketHistory) {
		RedpacketHistory detail = redpacketHistoryService.getOne(Condition.getQueryWrapper(redpacketHistory));
		return R.data(detail);
	}

	/**
	 * 分页 领红包记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入redpacketHistory")
	public R<IPage<RedpacketHistory>> list(RedpacketHistory redpacketHistory, Query query) {
		IPage<RedpacketHistory> pages = redpacketHistoryService.page(Condition.getPage(query), Condition.getQueryWrapper(redpacketHistory));
		return R.data(pages);
	}

	/**
	 * 自定义分页 领红包记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入redpacketHistory")
	public R<IPage<RedpacketHistoryVO>> page(RedpacketHistoryVO redpacketHistory, Query query) {
		IPage<RedpacketHistoryVO> pages = redpacketHistoryService.selectRedpacketHistoryPage(Condition.getPage(query), redpacketHistory);
		return R.data(pages);
	}

	/**
	 * 新增 领红包记录
	 */
    @ApiLog("新增 领红包记录")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入redpacketHistory")
	public R save(@Valid @RequestBody RedpacketHistory redpacketHistory) {
		return R.status(redpacketHistoryService.save(redpacketHistory));
	}

	/**
	 * 修改 领红包记录
	 */
    @ApiLog("修改 领红包记录")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入redpacketHistory")
	public R update(@Valid @RequestBody RedpacketHistory redpacketHistory) {
		return R.status(redpacketHistoryService.updateById(redpacketHistory));
	}

	/**
	 * 新增或修改 领红包记录
	 */
    @ApiLog("新增或修改 领红包记录")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入redpacketHistory")
	public R submit(@Valid @RequestBody RedpacketHistory redpacketHistory) {
		return R.status(redpacketHistoryService.saveOrUpdate(redpacketHistory));
	}


	/**
	 * 删除 领红包记录
	 */
    @ApiLog("删除 领红包记录")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(redpacketHistoryService.removeByIds(Func.toLongList(ids)));
	}
}
