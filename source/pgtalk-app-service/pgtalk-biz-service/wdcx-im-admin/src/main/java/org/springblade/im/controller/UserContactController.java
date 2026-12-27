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
import org.springblade.im.user.entity.UserContact;
import org.springblade.im.user.vo.UserContactVO;
import org.springblade.im.service.IUserContactService;
import org.springblade.core.boot.ctrl.BladeController;

/**
 * 用户通讯录 控制器
 *
 * @author BladeX
 * @since 2020-07-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/usercontact")
@Api(value = "用户通讯录", tags = "用户通讯录接口")
public class UserContactController extends BladeController {

	private final IUserContactService userContactService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入userContact")
	public R<UserContact> detail(UserContact userContact) {
		UserContact detail = userContactService.getOne(Condition.getQueryWrapper(userContact));
		return R.data(detail);
	}

	/**
	 * 分页 用户通讯录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入userContact")
	public R<IPage<UserContact>> list(UserContact userContact, Query query) {
		IPage<UserContact> pages = userContactService.page(Condition.getPage(query), Condition.getQueryWrapper(userContact));
		return R.data(pages);
	}

	/**
	 * 自定义分页 用户通讯录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入userContact")
	public R<IPage<UserContactVO>> page(UserContactVO userContact, Query query) {
		IPage<UserContactVO> pages = userContactService.selectUserContactPage(Condition.getPage(query), userContact);
		return R.data(pages);
	}

	/**
	 * 新增 用户通讯录
	 */
    @ApiLog("新增 用户通讯录")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入userContact")
	public R save(@Valid @RequestBody UserContact userContact) {
		return R.status(userContactService.save(userContact));
	}

	/**
	 * 修改 用户通讯录
	 */
    @ApiLog("修改 用户通讯录")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入userContact")
	public R update(@Valid @RequestBody UserContact userContact) {
		return R.status(userContactService.updateById(userContact));
	}

	/**
	 * 新增或修改 用户通讯录
	 */
    @ApiLog("新增或修改 用户通讯录")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入userContact")
	public R submit(@Valid @RequestBody UserContact userContact) {
		return R.status(userContactService.saveOrUpdate(userContact));
	}


	/**
	 * 删除 用户通讯录
	 */
    @ApiLog("删除 用户通讯录")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(userContactService.removeByIds(Func.toLongList(ids)));
	}


}
