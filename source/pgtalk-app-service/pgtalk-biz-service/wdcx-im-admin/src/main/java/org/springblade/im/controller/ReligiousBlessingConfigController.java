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
import org.springblade.im.excel.ReligiousBlessingConfigExcelVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.activity.entity.ReligiousBlessingConfig;
import org.springblade.im.activity.vo.ReligiousBlessingConfigVO;
import org.springblade.im.service.IReligiousBlessingConfigService;
import org.springblade.core.boot.ctrl.BladeController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 宗教祈福配置 控制器
 *
 * @author BladeX
 * @since 2022-01-06
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/religiousblessingconfig")
@Api(value = "宗教祈福配置", tags = "宗教祈福配置接口")
public class ReligiousBlessingConfigController extends BladeController {

	private final IReligiousBlessingConfigService religiousBlessingConfigService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入religiousBlessingConfig")
	public R<ReligiousBlessingConfig> detail(ReligiousBlessingConfig religiousBlessingConfig) {
		ReligiousBlessingConfig detail = religiousBlessingConfigService.getOne(Condition.getQueryWrapper(religiousBlessingConfig));
		return R.data(detail);
	}

	/**
	 * 分页 宗教祈福配置
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入religiousBlessingConfig")
	public R<IPage<ReligiousBlessingConfig>> list(ReligiousBlessingConfig religiousBlessingConfig, Query query) {
		IPage<ReligiousBlessingConfig> pages = religiousBlessingConfigService.page(Condition.getPage(query), Condition.getQueryWrapper(religiousBlessingConfig));
		return R.data(pages);
	}

	/**
	 * 自定义分页 宗教祈福配置
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入religiousBlessingConfig")
	public R<IPage<ReligiousBlessingConfigVO>> page(ReligiousBlessingConfigVO religiousBlessingConfig, Query query) {
		IPage<ReligiousBlessingConfigVO> pages = religiousBlessingConfigService.selectReligiousBlessingConfigPage(Condition.getPage(query), religiousBlessingConfig);
		return R.data(pages);
	}

	/**
	 * 新增 宗教祈福配置
	 */
    @ApiLog("新增 宗教祈福配置")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入religiousBlessingConfig")
	public R save(@Valid @RequestBody ReligiousBlessingConfig religiousBlessingConfig) {
		return R.status(religiousBlessingConfigService.save(religiousBlessingConfig));
	}

	/**
	 * 修改 宗教祈福配置
	 */
    @ApiLog("修改 宗教祈福配置")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入religiousBlessingConfig")
	public R update(@Valid @RequestBody ReligiousBlessingConfig religiousBlessingConfig) {
		return R.status(religiousBlessingConfigService.updateById(religiousBlessingConfig));
	}

	/**
	 * 新增或修改 宗教祈福配置
	 */
    @ApiLog("新增或修改 宗教祈福配置")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入religiousBlessingConfig")
	public R submit(@Valid @RequestBody ReligiousBlessingConfig religiousBlessingConfig) {
		return R.status(religiousBlessingConfigService.saveOrUpdate(religiousBlessingConfig));
	}


	/**
	 * 删除 宗教祈福配置
	 */
    @ApiLog("删除 宗教祈福配置")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(religiousBlessingConfigService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 宗教祈福配置
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入religiousBlessingConfig")
    public void export(ReligiousBlessingConfig religiousBlessingConfig, HttpServletResponse response) {
        List<ReligiousBlessingConfigExcelVo> list = religiousBlessingConfigService.exportReligiousBlessingConfig(religiousBlessingConfig);
        ExcelUtil.export(response, "宗教祈福配置" + DateUtil.time(), "宗教祈福配置", list, ReligiousBlessingConfigExcelVo.class);
    }

}
