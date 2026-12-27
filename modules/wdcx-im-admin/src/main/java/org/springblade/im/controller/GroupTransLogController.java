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
import org.springblade.im.group.entity.GroupTransLog;
import org.springblade.im.group.vo.GroupTransLogVO;
import org.springblade.im.service.IGroupTransLogService;
import org.springblade.core.boot.ctrl.BladeController;

/**
 * 群组转移日志 控制器
 *
 * @author BladeX
 * @since 2020-07-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/grouptranslog")
@Api(value = "群组转移日志", tags = "群组转移日志接口")
public class GroupTransLogController extends BladeController {

	private final IGroupTransLogService groupTransLogService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入groupTransLog")
	public R<GroupTransLog> detail(GroupTransLog groupTransLog) {
		GroupTransLog detail = groupTransLogService.getOne(Condition.getQueryWrapper(groupTransLog));
		return R.data(detail);
	}

	/**
	 * 分页 群组转移日志
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入groupTransLog")
	public R<IPage<GroupTransLog>> list(GroupTransLog groupTransLog, Query query) {
		IPage<GroupTransLog> pages = groupTransLogService.page(Condition.getPage(query), Condition.getQueryWrapper(groupTransLog));
		return R.data(pages);
	}

	/**
	 * 自定义分页 群组转移日志
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入groupTransLog")
	public R<IPage<GroupTransLogVO>> page(GroupTransLogVO groupTransLog, Query query) {
		IPage<GroupTransLogVO> pages = groupTransLogService.selectGroupTransLogPage(Condition.getPage(query), groupTransLog);
		return R.data(pages);
	}

	/**
	 * 新增 群组转移日志
	 */
    @ApiLog("新增 群组转移日志")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入groupTransLog")
	public R save(@Valid @RequestBody GroupTransLog groupTransLog) {
		return R.status(groupTransLogService.save(groupTransLog));
	}

	/**
	 * 修改 群组转移日志
	 */
    @ApiLog("修改 群组转移日志")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入groupTransLog")
	public R update(@Valid @RequestBody GroupTransLog groupTransLog) {
		return R.status(groupTransLogService.updateById(groupTransLog));
	}

	/**
	 * 新增或修改 群组转移日志
	 */
    @ApiLog("新增或修改 群组转移日志")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入groupTransLog")
	public R submit(@Valid @RequestBody GroupTransLog groupTransLog) {
		return R.status(groupTransLogService.saveOrUpdate(groupTransLog));
	}


	/**
	 * 删除 群组转移日志
	 */
    @ApiLog("删除 群组转移日志")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(groupTransLogService.removeByIds(Func.toLongList(ids)));
	}


}
