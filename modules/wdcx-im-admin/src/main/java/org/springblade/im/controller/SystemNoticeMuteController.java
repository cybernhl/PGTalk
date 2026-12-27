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
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.im.excel.SystemNoticeMuteExcelVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.user.entity.SystemNoticeMute;
import org.springblade.im.user.vo.SystemNoticeMuteVO;
import org.springblade.im.service.ISystemNoticeMuteService;
import org.springblade.core.boot.ctrl.BladeController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 系統通知提醒 控制器
 *
 * @author BladeX
 * @since 2022-01-14
 */
@RestController
@AllArgsConstructor
@RequestMapping("/systemnoticemute")
@Api(value = "系統通知提醒", tags = "系統通知提醒接口")
public class SystemNoticeMuteController extends BladeController {

	private final ISystemNoticeMuteService systemNoticeMuteService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入systemNoticeMute")
	public R<SystemNoticeMute> detail(SystemNoticeMute systemNoticeMute) {
		SystemNoticeMute detail = systemNoticeMuteService.getOne(Condition.getQueryWrapper(systemNoticeMute));
		return R.data(detail);
	}

	/**
	 * 分页 系統通知提醒
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入systemNoticeMute")
	public R<IPage<SystemNoticeMute>> list(SystemNoticeMute systemNoticeMute, Query query) {
		IPage<SystemNoticeMute> pages = systemNoticeMuteService.page(Condition.getPage(query), Condition.getQueryWrapper(systemNoticeMute));
		return R.data(pages);
	}

	/**
	 * 自定义分页 系統通知提醒
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入systemNoticeMute")
	public R<IPage<SystemNoticeMuteVO>> page(SystemNoticeMuteVO systemNoticeMute, Query query) {
		IPage<SystemNoticeMuteVO> pages = systemNoticeMuteService.selectSystemNoticeMutePage(Condition.getPage(query), systemNoticeMute);
		return R.data(pages);
	}

	/**
	 * 新增 系統通知提醒
	 */
    @ApiLog("新增 系統通知提醒")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入systemNoticeMute")
	public R save(@Valid @RequestBody SystemNoticeMute systemNoticeMute) {
		return R.status(systemNoticeMuteService.save(systemNoticeMute));
	}

	/**
	 * 修改 系統通知提醒
	 */
    @ApiLog("修改 系統通知提醒")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入systemNoticeMute")
	public R update(@Valid @RequestBody SystemNoticeMute systemNoticeMute) {
		return R.status(systemNoticeMuteService.updateById(systemNoticeMute));
	}

	/**
	 * 新增或修改 系統通知提醒
	 */
    @ApiLog("新增或修改 系統通知提醒")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入systemNoticeMute")
	public R submit(@Valid @RequestBody SystemNoticeMute systemNoticeMute) {
		return R.status(systemNoticeMuteService.saveOrUpdate(systemNoticeMute));
	}


	/**
	 * 删除 系統通知提醒
	 */
    @ApiLog("删除 系統通知提醒")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(systemNoticeMuteService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 系統通知提醒
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入systemNoticeMute")
    public void export(SystemNoticeMute systemNoticeMute, HttpServletResponse response) {
        List<SystemNoticeMuteExcelVo> list = systemNoticeMuteService.exportSystemNoticeMute(systemNoticeMute);
        ExcelUtil.export(response, "系統通知提醒" + DateUtil.time(), "系統通知提醒", list, SystemNoticeMuteExcelVo.class);
    }

}
