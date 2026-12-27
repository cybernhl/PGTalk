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
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.ReligiousBlessingUser;
import org.springblade.im.activity.vo.ReligiousBlessingUserVO;
import org.springblade.im.excel.ReligiousBlessingUserExcelVo;
import org.springblade.im.service.IReligiousBlessingUserService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 宗教祈福用戶 控制器
 *
 * @author BladeX
 * @since 2022-01-10
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/religiousblessinguser")
@Api(value = "宗教祈福用戶", tags = "宗教祈福用戶接口")
public class ReligiousBlessingUserController extends BladeController {

	private final IReligiousBlessingUserService religiousBlessingUserService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入religiousBlessingUser")
	public R<ReligiousBlessingUser> detail(ReligiousBlessingUser religiousBlessingUser) {
		ReligiousBlessingUser detail = religiousBlessingUserService.getOne(Condition.getQueryWrapper(religiousBlessingUser));
		return R.data(detail);
	}

	/**
	 * 分页 宗教祈福用戶
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入religiousBlessingUser")
	public R<IPage<ReligiousBlessingUser>> list(ReligiousBlessingUser religiousBlessingUser, Query query) {
		IPage<ReligiousBlessingUser> pages = religiousBlessingUserService.page(Condition.getPage(query), Condition.getQueryWrapper(religiousBlessingUser));
		return R.data(pages);
	}

	/**
	 * 自定义分页 宗教祈福用戶
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入religiousBlessingUser")
	public R<IPage<ReligiousBlessingUserVO>> page(ReligiousBlessingUserVO religiousBlessingUser, Query query) {
		IPage<ReligiousBlessingUserVO> pages = religiousBlessingUserService.selectReligiousBlessingUserPage(Condition.getPage(query), religiousBlessingUser);
		return R.data(pages);
	}

	/**
	 * 新增 宗教祈福用戶
	 */
    @ApiLog("新增 宗教祈福用戶")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入religiousBlessingUser")
	public R save(@Valid @RequestBody ReligiousBlessingUser religiousBlessingUser) {
		return R.status(religiousBlessingUserService.save(religiousBlessingUser));
	}

	/**
	 * 修改 宗教祈福用戶
	 */
    @ApiLog("修改 宗教祈福用戶")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入religiousBlessingUser")
	public R update(@Valid @RequestBody ReligiousBlessingUser religiousBlessingUser) {
		return R.status(religiousBlessingUserService.updateById(religiousBlessingUser));
	}

	/**
	 * 新增或修改 宗教祈福用戶
	 */
    @ApiLog("新增或修改 宗教祈福用戶")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入religiousBlessingUser")
	public R submit(@Valid @RequestBody ReligiousBlessingUser religiousBlessingUser) {
		return R.status(religiousBlessingUserService.saveOrUpdate(religiousBlessingUser));
	}


	/**
	 * 删除 宗教祈福用戶
	 */
    @ApiLog("删除 宗教祈福用戶")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(religiousBlessingUserService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 宗教祈福用戶
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入religiousBlessingUser")
    public void export(ReligiousBlessingUser religiousBlessingUser, HttpServletResponse response) {
        List<ReligiousBlessingUserExcelVo> list = religiousBlessingUserService.exportReligiousBlessingUser(religiousBlessingUser);
        ExcelUtil.export(response, "宗教祈福用戶" + DateUtil.time(), "宗教祈福用戶", list, ReligiousBlessingUserExcelVo.class);
    }

}
