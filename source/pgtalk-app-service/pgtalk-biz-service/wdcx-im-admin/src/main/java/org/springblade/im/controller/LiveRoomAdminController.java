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
import org.springblade.im.excel.LiveRoomAdminExcelVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.live.entity.LiveRoomAdmin;
import org.springblade.im.live.vo.LiveRoomAdminVO;
import org.springblade.im.service.ILiveRoomAdminService;
import org.springblade.core.boot.ctrl.BladeController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 直播間管理員 控制器
 *
 * @author BladeX
 * @since 2022-04-26
 */
@RestController
@AllArgsConstructor
@RequestMapping("/liveroomadmin")
@Api(value = "直播間管理員", tags = "直播間管理員接口")
public class LiveRoomAdminController extends BladeController {

	private final ILiveRoomAdminService liveRoomAdminService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveRoomAdmin")
	public R<LiveRoomAdmin> detail(LiveRoomAdmin liveRoomAdmin) {
		LiveRoomAdmin detail = liveRoomAdminService.getOne(Condition.getQueryWrapper(liveRoomAdmin));
		return R.data(detail);
	}

	/**
	 * 分页 直播間管理員
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入liveRoomAdmin")
	public R<IPage<LiveRoomAdmin>> list(LiveRoomAdmin liveRoomAdmin, Query query) {
		IPage<LiveRoomAdmin> pages = liveRoomAdminService.page(Condition.getPage(query), Condition.getQueryWrapper(liveRoomAdmin));
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播間管理員
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveRoomAdmin")
	public R<IPage<LiveRoomAdminVO>> page(LiveRoomAdminVO liveRoomAdmin, Query query) {
		IPage<LiveRoomAdminVO> pages = liveRoomAdminService.selectLiveRoomAdminPage(Condition.getPage(query), liveRoomAdmin);
		return R.data(pages);
	}

	/**
	 * 新增 直播間管理員
	 */
    @ApiLog("新增 直播間管理員")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveRoomAdmin")
	public R save(@Valid @RequestBody LiveRoomAdmin liveRoomAdmin) {
		return R.status(liveRoomAdminService.save(liveRoomAdmin));
	}

	/**
	 * 修改 直播間管理員
	 */
    @ApiLog("修改 直播間管理員")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveRoomAdmin")
	public R update(@Valid @RequestBody LiveRoomAdmin liveRoomAdmin) {
		return R.status(liveRoomAdminService.updateById(liveRoomAdmin));
	}

	/**
	 * 新增或修改 直播間管理員
	 */
    @ApiLog("新增或修改 直播間管理員")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveRoomAdmin")
	public R submit(@Valid @RequestBody LiveRoomAdmin liveRoomAdmin) {
		return R.status(liveRoomAdminService.saveOrUpdate(liveRoomAdmin));
	}


	/**
	 * 删除 直播間管理員
	 */
    @ApiLog("删除 直播間管理員")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveRoomAdminService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 直播間管理員
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入liveRoomAdmin")
    public void export(LiveRoomAdmin liveRoomAdmin, HttpServletResponse response) {
        List<LiveRoomAdminExcelVo> list = liveRoomAdminService.exportLiveRoomAdmin(liveRoomAdmin);
        ExcelUtil.export(response, "直播間管理員" + DateUtil.time(), "直播間管理員", list, LiveRoomAdminExcelVo.class);
    }

}
