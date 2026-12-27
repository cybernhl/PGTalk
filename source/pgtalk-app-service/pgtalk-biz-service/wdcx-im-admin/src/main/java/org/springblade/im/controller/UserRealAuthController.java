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
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.user.dto.UserRealAuthDTO;
import org.springblade.im.user.entity.UserRealAuth;
import org.springblade.im.excel.UserRealAuthExcelVo;
import org.springblade.im.service.IUserRealAuthService;
import org.springblade.im.user.vo.UserRealAuthVO;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 实名认证 控制器
 *
 * @author BladeX
 * @since 2020-11-02
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/userrealauth")
@Api(value = "实名认证", tags = "实名认证接口")
public class UserRealAuthController extends BladeController {

	private final IUserRealAuthService userRealAuthService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入userRealAuth")
	public R<UserRealAuthVO> detail(UserRealAuth userRealAuth) {
		return userRealAuthService.detail(userRealAuth);
	}

	/**
	 * 分页 实名认证
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入userRealAuth")
	public R<IPage<UserRealAuth>> list(UserRealAuth userRealAuth, Query query) {
		IPage<UserRealAuth> pages = userRealAuthService.page(Condition.getPage(query), Condition.getQueryWrapper(userRealAuth));
		return R.data(pages);
	}

	/**
	 * 自定义分页 实名认证
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "实名认证列表", notes = "传入userRealAuth")
	public R<IPage<UserRealAuthVO>> page(UserRealAuthDTO userRealAuth, Query query) {
		IPage<UserRealAuthVO> pages = userRealAuthService.selectUserRealAuthPage(Condition.getPage(query), userRealAuth);
		return R.data(pages);
	}

	/**
	 * 新增 实名认证
	 */
    @ApiLog("新增 实名认证")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入userRealAuth")
	public R save(@Valid @RequestBody UserRealAuth userRealAuth) {
		return R.status(userRealAuthService.save(userRealAuth));
	}

	/**
	 * 修改 实名认证
	 */
    @ApiLog("修改 实名认证")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入userRealAuth")
	public R update(@Valid @RequestBody UserRealAuth userRealAuth) {
		return R.status(userRealAuthService.updateById(userRealAuth));
	}

	/**
	 * 新增或修改 实名认证
	 */
    @ApiLog("审核 实名认证")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "审核", notes = "传入userRealAuth")
	public R submit(@Valid @RequestBody UserRealAuth userRealAuth) {
		return userRealAuthService.review(userRealAuth);
	}


	/**
	 * 删除 实名认证
	 */
    @ApiLog("删除 实名认证")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(userRealAuthService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/export")
	@ApiOperationSupport(order =4)
	@ApiOperation(value = "导出身分認證", notes = "传入userRealAuth")
	public void export(UserRealAuthDTO userRealAuth, HttpServletResponse response) {
		List<UserRealAuthExcelVo> list = userRealAuthService.exportUserRealAuth(userRealAuth);
		ExcelUtil.export(response, "身分認證数据" + DateUtil.time(), "身分認證表", list, UserRealAuthExcelVo.class);
	}
}
