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
import org.springblade.im.group.entity.GroupMemberLog;
import org.springblade.im.group.vo.GroupMemberLogVO;
import org.springblade.im.service.IGroupMemberLogService;
import org.springblade.core.boot.ctrl.BladeController;

/**
 * 群组成员变更日志 控制器
 *
 * @author BladeX
 * @since 2020-07-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/groupmemberlog")
@Api(value = "群组成员变更日志", tags = "群组成员变更日志接口")
public class GroupMemberLogController extends BladeController {

	private final IGroupMemberLogService groupMemberLogService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入groupMemberLog")
	public R<GroupMemberLog> detail(GroupMemberLog groupMemberLog) {
		GroupMemberLog detail = groupMemberLogService.getOne(Condition.getQueryWrapper(groupMemberLog));
		return R.data(detail);
	}

	/**
	 * 分页 群组成员变更日志
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入groupMemberLog")
	public R<IPage<GroupMemberLog>> list(GroupMemberLog groupMemberLog, Query query) {
		IPage<GroupMemberLog> pages = groupMemberLogService.page(Condition.getPage(query), Condition.getQueryWrapper(groupMemberLog));
		return R.data(pages);
	}

	/**
	 * 自定义分页 群组成员变更日志
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入groupMemberLog")
	public R<IPage<GroupMemberLogVO>> page(GroupMemberLogVO groupMemberLog, Query query) {
		IPage<GroupMemberLogVO> pages = groupMemberLogService.selectGroupMemberLogPage(Condition.getPage(query), groupMemberLog);
		return R.data(pages);
	}

	/**
	 * 新增 群组成员变更日志
	 */
    @ApiLog("新增 群组成员变更日志")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入groupMemberLog")
	public R save(@Valid @RequestBody GroupMemberLog groupMemberLog) {
		return R.status(groupMemberLogService.save(groupMemberLog));
	}

	/**
	 * 修改 群组成员变更日志
	 */
    @ApiLog("修改 群组成员变更日志")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入groupMemberLog")
	public R update(@Valid @RequestBody GroupMemberLog groupMemberLog) {
		return R.status(groupMemberLogService.updateById(groupMemberLog));
	}

	/**
	 * 新增或修改 群组成员变更日志
	 */
    @ApiLog("新增或修改 群组成员变更日志")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入groupMemberLog")
	public R submit(@Valid @RequestBody GroupMemberLog groupMemberLog) {
		return R.status(groupMemberLogService.saveOrUpdate(groupMemberLog));
	}


	/**
	 * 删除 群组成员变更日志
	 */
    @ApiLog("删除 群组成员变更日志")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(groupMemberLogService.removeByIds(Func.toLongList(ids)));
	}


}
