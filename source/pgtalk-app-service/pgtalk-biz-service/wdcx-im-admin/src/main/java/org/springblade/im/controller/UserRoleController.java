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
import org.springblade.core.secure.annotation.PreAuth;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.constant.RoleConstant;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.user.dto.UserRoleDTO;
import org.springblade.im.user.entity.UserRole;
import org.springblade.im.service.IUserRoleService;
import org.springblade.im.user.vo.UserRoleVO;
import org.springblade.im.wrapper.UserRoleWrapper;
import org.springblade.system.cache.SysCache;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * IM用户角色关联表 控制器
 *
 * @author BladeX
 * @since 2020-09-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/userrole")
@PreAuth(RoleConstant.HAS_ROLE_ADMIN)
@Api(value = "IM用户角色关联表", tags = "IM用户角色关联表接口")
public class UserRoleController extends BladeController {

	private final IUserRoleService userRoleService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入userRole")
	public R<UserRole> detail(UserRole userRole) {
		UserRole detail = userRoleService.getOne(Condition.getQueryWrapper(userRole));
		return R.data(UserRoleWrapper.build().entityVO(detail));
	}

	/**
	 * 分页 IM用户角色关联表
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入userRole")
	public R<IPage<UserRole>> list(UserRole userRole, Query query) {
		IPage<UserRole> pages = userRoleService.page(Condition.getPage(query), Condition.getQueryWrapper(userRole));
		return R.data(pages);
	}

	/**
	 * 自定义分页 IM用户角色关联表
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "IM用户角色关联表", notes = "传入userRole")
	public R<IPage<UserRoleVO>> page(UserRole userRole, Query query) {
		IPage<UserRoleVO> pages = userRoleService.selectUserRolePage(Condition.getPage(query), userRole);
		return R.data(UserRoleWrapper.build().pageVO2(pages));
	}

	/**
	 * 新增 IM用户角色关联表
	 */
    @ApiLog("新增 IM用户角色关联表")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入userRole")
	public R save(@Valid @RequestBody UserRole userRole) {
		return R.status(userRoleService.save(userRole));
	}

	/**
	 * 修改 IM用户角色关联表
	 */
    @ApiLog("修改 IM用户角色关联表")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入userRole")
	public R update(@Valid @RequestBody UserRole userRole) {
		return R.status(userRoleService.updateById(userRole));
	}

	/**
	 * 新增或修改 IM用户角色关联表
	 */
    @ApiLog("新增或修改 IM用户角色关联表")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入userRole")
	public R submit(@Valid @RequestBody UserRoleDTO userRole) {
    	userRole.setRoleId(SysCache.getRoleIds(AuthUtil.getTenantId(), userRole.getRoleName()));
		return R.status(userRoleService.saveOrUpdate(userRole));
	}


	/**
	 * 删除 IM用户角色关联表
	 */
    @ApiLog("删除 IM用户角色关联表")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(userRoleService.removeByIds(Func.toLongList(ids)));
	}

}
