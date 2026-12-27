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
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.excel.FriendExcelVo;
import org.springblade.im.friend.dto.FriendDTO;
import org.springblade.im.friend.entity.Friend;
import org.springblade.im.friend.vo.FriendVO;
import org.springblade.im.service.IFriendService;
import org.springblade.im.wrapper.FriendWrapper;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 好友列表 控制器
 *
 * @author Tyd
 * @since 2020-03-16
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/friend")
@Api(value = "好友列表", tags = "好友列表接口")
public class FriendController extends BladeController {

	private IFriendService friendService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入friend")
	public R<FriendVO> detail(Friend friend) {
		Friend detail = friendService.getOne(Condition.getQueryWrapper(friend));
		return R.data(FriendWrapper.build().entityVO(detail));
	}

	/**
	 * 分页 好友列表
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入friend")
	public R<IPage<FriendVO>> list(Friend friend, Query query) {
		IPage<Friend> pages = friendService.page(Condition.getPage(query), Condition.getQueryWrapper(friend));
		return R.data(FriendWrapper.build().pageVO(pages));
	}


	/**
	 * 自定义分页 好友列表
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "好友列表", notes = "传入friend")
	public R<IPage<FriendVO>> page(FriendDTO friend, Query query) {
		IPage<FriendVO> pages = friendService.selectFriendPage(Condition.getPage(query), friend);
		return R.data(pages);
	}

	/**
	 * 新增 好友列表
	 */
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入friend")
	public R save(@Valid @RequestBody Friend friend) {
		return R.status(friendService.save(friend));
	}

	/**
	 * 修改 好友列表
	 */
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入friend")
	public R update(@Valid @RequestBody Friend friend) {
		return R.status(friendService.updateById(friend));
	}

	/**
	 * 新增或修改 好友列表
	 */
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入friend")
	public R submit(@Valid @RequestBody Friend friend) {
		return R.status(friendService.saveOrUpdate(friend));
	}


	/**
	 * 删除 好友列表
	 */
	@PostMapping("/remove")
	@ApiOperationSupport(order = 7)
	@ApiOperation(value = "逻辑删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(friendService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/export")
	@ApiOperationSupport(order =4)
	@ApiOperation(value = "导出好友", notes = "传入friend")
	public void export(FriendDTO friend, HttpServletResponse response){
		List<FriendExcelVo> list = friendService.exportFriend(friend);
		ExcelUtil.export(response, "好友記錄" + DateUtil.time(), "好友記錄", list, FriendExcelVo.class);
	}

	/**
	 * 補齊好友粉絲互相關注
	 */
	@GetMapping("/repairFriendSubscribe")
	@ApiOperationSupport(order = 7)
	public R repairFriendSubscribe() {
		friendService.repairFriendSubscribe();
		return R.success("成功");
	}
}
