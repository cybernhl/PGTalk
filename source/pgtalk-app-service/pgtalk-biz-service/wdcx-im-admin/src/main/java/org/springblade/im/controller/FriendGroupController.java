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
import org.springblade.im.friend.entity.FriendGroup;
import org.springblade.im.friend.vo.FriendGroupVO;
import org.springframework.web.bind.annotation.*;
import org.springblade.im.service.IFriendGroupService;
import org.springblade.core.boot.ctrl.BladeController;

/**
 * 好友分组 控制器
 *
 * @author BladeX
 * @since 2020-07-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/friendgroup")
@Api(value = "好友分组", tags = "好友分组接口")
public class FriendGroupController extends BladeController {

	private final IFriendGroupService friendGroupService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入friendGroup")
	public R<FriendGroup> detail(FriendGroup friendGroup) {
		FriendGroup detail = friendGroupService.getOne(Condition.getQueryWrapper(friendGroup));
		return R.data(detail);
	}

	/**
	 * 分页 好友分组
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入friendGroup")
	public R<IPage<FriendGroup>> list(FriendGroup friendGroup, Query query) {
		IPage<FriendGroup> pages = friendGroupService.page(Condition.getPage(query), Condition.getQueryWrapper(friendGroup));
		return R.data(pages);
	}

	/**
	 * 自定义分页 好友分组
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入friendGroup")
	public R<IPage<FriendGroupVO>> page(FriendGroupVO friendGroup, Query query) {
		IPage<FriendGroupVO> pages = friendGroupService.selectFriendGroupPage(Condition.getPage(query), friendGroup);
		return R.data(pages);
	}

	/**
	 * 新增 好友分组
	 */
    @ApiLog("新增 好友分组")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入friendGroup")
	public R save(@Valid @RequestBody FriendGroup friendGroup) {
		return R.status(friendGroupService.save(friendGroup));
	}

	/**
	 * 修改 好友分组
	 */
    @ApiLog("修改 好友分组")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入friendGroup")
	public R update(@Valid @RequestBody FriendGroup friendGroup) {
		return R.status(friendGroupService.updateById(friendGroup));
	}

	/**
	 * 新增或修改 好友分组
	 */
    @ApiLog("新增或修改 好友分组")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入friendGroup")
	public R submit(@Valid @RequestBody FriendGroup friendGroup) {
		return R.status(friendGroupService.saveOrUpdate(friendGroup));
	}


	/**
	 * 删除 好友分组
	 */
    @ApiLog("删除 好友分组")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(friendGroupService.removeByIds(Func.toLongList(ids)));
	}


}
