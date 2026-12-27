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
import org.springblade.im.group.entity.GroupBlacklist;
import org.springblade.im.service.IGroupBlacklistService;
import org.springblade.im.group.vo.GroupBlacklistVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 群组黑名单 控制器
 *
 * @author BladeX
 * @since 2020-07-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/groupblacklist")
@Api(value = "群组黑名单", tags = "群组黑名单接口")
public class GroupBlacklistController extends BladeController {

	private final IGroupBlacklistService groupBlacklistService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入groupBlacklist")
	public R<GroupBlacklist> detail(GroupBlacklist groupBlacklist) {
		GroupBlacklist detail = groupBlacklistService.getOne(Condition.getQueryWrapper(groupBlacklist));
		return R.data(detail);
	}

	/**
	 * 分页 群组黑名单
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入groupBlacklist")
	public R<IPage<GroupBlacklist>> list(GroupBlacklist groupBlacklist, Query query) {
		IPage<GroupBlacklist> pages = groupBlacklistService.page(Condition.getPage(query), Condition.getQueryWrapper(groupBlacklist));
		return R.data(pages);
	}

	/**
	 * 自定义分页 群组黑名单
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入groupBlacklist")
	public R<IPage<GroupBlacklistVO>> page(GroupBlacklistVO groupBlacklist, Query query) {
		IPage<GroupBlacklistVO> pages = groupBlacklistService.selectGroupBlacklistPage(Condition.getPage(query), groupBlacklist);
		return R.data(pages);
	}

	/**
	 * 新增 群组黑名单
	 */
    @ApiLog("新增 群组黑名单")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入groupBlacklist")
	public R save(@Valid @RequestBody GroupBlacklist groupBlacklist) {
		return R.status(groupBlacklistService.save(groupBlacklist));
	}

	/**
	 * 修改 群组黑名单
	 */
    @ApiLog("修改 群组黑名单")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入groupBlacklist")
	public R update(@Valid @RequestBody GroupBlacklist groupBlacklist) {
		return R.status(groupBlacklistService.updateById(groupBlacklist));
	}

	/**
	 * 新增或修改 群组黑名单
	 */
    @ApiLog("新增或修改 群组黑名单")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入groupBlacklist")
	public R submit(@Valid @RequestBody GroupBlacklist groupBlacklist) {
		return R.status(groupBlacklistService.saveOrUpdate(groupBlacklist));
	}


	/**
	 * 删除 群组黑名单
	 */
    @ApiLog("删除 群组黑名单")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(groupBlacklistService.removeByIds(Func.toLongList(ids)));
	}


}
