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
import org.springblade.im.excel.LiveSpecialEfficacyExcelVo;
import org.springblade.im.live.entity.LiveSpecialEfficacy;
import org.springblade.im.live.vo.LiveSpecialEfficacyVO;
import org.springblade.im.service.ILiveSpecialEfficacyService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 直播特效 控制器
 *
 * @author BladeX
 * @since 2022-01-19
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/livespecialefficacy")
@Api(value = "直播特效", tags = "直播特效接口")
public class LiveSpecialEfficacyController extends BladeController {

	private final ILiveSpecialEfficacyService liveSpecialEfficacyService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveSpecialEfficacy")
	public R<LiveSpecialEfficacy> detail(LiveSpecialEfficacy liveSpecialEfficacy) {
		LiveSpecialEfficacy detail = liveSpecialEfficacyService.getOne(Condition.getQueryWrapper(liveSpecialEfficacy));
		return R.data(detail);
	}

	/**
	 * 分页 直播特效
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "直播特效列表", notes = "传入liveSpecialEfficacy")
	public R<IPage<LiveSpecialEfficacy>> list(@ApiIgnore @RequestParam Map<String, Object> liveSpecialEfficacy, Query query) {
		IPage<LiveSpecialEfficacy> pages = liveSpecialEfficacyService.page(Condition.getPage(query), Condition.getQueryWrapper(liveSpecialEfficacy, LiveSpecialEfficacy.class).lambda().orderByDesc(LiveSpecialEfficacy::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播特效
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveSpecialEfficacy")
	public R<IPage<LiveSpecialEfficacyVO>> page(LiveSpecialEfficacyVO liveSpecialEfficacy, Query query) {
		IPage<LiveSpecialEfficacyVO> pages = liveSpecialEfficacyService.selectLiveSpecialEfficacyPage(Condition.getPage(query), liveSpecialEfficacy);
		return R.data(pages);
	}

	/**
	 * 新增 直播特效
	 */
	@CacheEvict(cacheNames = "LiveSpecialEfficacyCache", key = "#liveSpecialEfficacy.specialEfficacyType")
    @ApiLog("新增 直播特效")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveSpecialEfficacy")
	public R save(@Valid @RequestBody LiveSpecialEfficacy liveSpecialEfficacy) {
		return R.status(liveSpecialEfficacyService.save(liveSpecialEfficacy));
	}

	/**
	 * 修改 直播特效
	 */
	@CacheEvict(cacheNames = "LiveSpecialEfficacyCache", key = "#liveSpecialEfficacy.specialEfficacyType")
    @ApiLog("修改 直播特效")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "上下架", notes = "传入liveSpecialEfficacy")
	public R update(@Valid @RequestBody LiveSpecialEfficacy liveSpecialEfficacy) {
		return R.status(liveSpecialEfficacyService.updateById(liveSpecialEfficacy));
	}

	/**
	 * 新增或修改 直播特效
	 */
	@CacheEvict(cacheNames = "LiveSpecialEfficacyCache", key = "#liveSpecialEfficacy.specialEfficacyType")
    @ApiLog("新增或修改 直播特效")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveSpecialEfficacy")
	public R submit(@Valid @RequestBody LiveSpecialEfficacy liveSpecialEfficacy) {
		return R.status(liveSpecialEfficacyService.saveOrUpdate(liveSpecialEfficacy));
	}


	/**
	 * 删除 直播特效
	 */
    @ApiLog("删除 直播特效")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveSpecialEfficacyService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 直播特效
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入liveSpecialEfficacy")
    public void export(LiveSpecialEfficacy liveSpecialEfficacy, HttpServletResponse response) {
        List<LiveSpecialEfficacyExcelVo> list = liveSpecialEfficacyService.exportLiveSpecialEfficacy(liveSpecialEfficacy);
        ExcelUtil.export(response, "直播特效" + DateUtil.time(), "直播特效", list, LiveSpecialEfficacyExcelVo.class);
    }

}
