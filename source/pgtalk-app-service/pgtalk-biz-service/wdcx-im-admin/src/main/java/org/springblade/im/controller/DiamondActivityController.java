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

import io.swagger.annotations.*;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import lombok.AllArgsConstructor;
import javax.validation.Valid;

import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.finance.dto.DiamondActivityDTO;
import org.springframework.web.bind.annotation.*;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.im.excel.DiamondActivityExcelVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.finance.entity.DiamondActivity;
import org.springblade.im.finance.vo.DiamondActivityVO;
import org.springblade.im.service.IDiamondActivityService;
import org.springblade.core.boot.ctrl.BladeController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 鑽石活动 控制器
 *
 * @author BladeX
 * @since 2022-10-21
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/diamondactivity")
@Api(value = "鑽石活动", tags = "鑽石活动接口")
public class DiamondActivityController extends BladeController {

	private final IDiamondActivityService diamondActivityService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入diamondActivity")
	public R<DiamondActivity> detail(DiamondActivity diamondActivity) {
		return R.data(diamondActivityService.detail(diamondActivity));
	}

	/**
	 * 分页 鑽石活动
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string")
	})
	@ApiOperation(value = "鑽石活动", notes = "传入diamondActivity")
	public R<IPage<DiamondActivity>> list(@RequestParam Map<String, Object> diamondActivity, Query query) {
		IPage<DiamondActivity> pages = diamondActivityService.page(Condition.getPage(query), Condition.getQueryWrapper(diamondActivity, DiamondActivity.class).lambda().orderByDesc(DiamondActivity::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 鑽石活动
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入diamondActivity")
	public R<IPage<DiamondActivityVO>> page(DiamondActivityVO diamondActivity, Query query) {
		IPage<DiamondActivityVO> pages = diamondActivityService.selectDiamondActivityPage(Condition.getPage(query), diamondActivity);
		return R.data(pages);
	}

	/**
	 * 新增 鑽石活动
	 */
    @ApiLog("新增 鑽石活动")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入diamondActivity")
	public R save(@Valid @RequestBody DiamondActivity diamondActivity) {
		return R.status(diamondActivityService.save(diamondActivity));
	}

	/**
	 * 修改 鑽石活动
	 */
    @ApiLog("修改 鑽石活动")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入diamondActivity")
	public R update(@Valid @RequestBody DiamondActivity diamondActivity) {
		return R.status(diamondActivityService.updateById(diamondActivity));
	}

	/**
	 * 新增或修改 鑽石活动
	 */
    @ApiLog("新增或修改 鑽石活动")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入diamondActivity")
	public R submit(@Valid @RequestBody DiamondActivityDTO diamondActivity) {
		return R.status(diamondActivityService.submitDiamondActivity(diamondActivity));
	}


	/**
	 * 删除 鑽石活动
	 */
    @ApiLog("删除 鑽石活动")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(diamondActivityService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 鑽石活动
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入diamondActivity")
    public void export(DiamondActivity diamondActivity, HttpServletResponse response) {
        List<DiamondActivityExcelVo> list = diamondActivityService.exportDiamondActivity(diamondActivity);
        ExcelUtil.export(response, "鑽石活动" + DateUtil.time(), "鑽石活动", list, DiamondActivityExcelVo.class);
    }

}
