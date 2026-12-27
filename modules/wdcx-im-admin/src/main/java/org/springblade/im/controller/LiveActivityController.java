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
import org.springblade.im.excel.LiveActivityExcelVo;
import org.springblade.im.live.entity.LiveActivity;
import org.springblade.im.live.vo.LiveActivityVO;
import org.springblade.im.service.ILiveActivityService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 直播榜單活動 控制器
 *
 * @author BladeX
 * @since 2022-12-16
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/liveactivity")
@Api(value = "直播榜單活動", tags = "直播榜單活動接口")
public class LiveActivityController extends BladeController {

	private final ILiveActivityService liveActivityService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveActivity")
	public R<LiveActivity> detail(LiveActivity liveActivity) {
		LiveActivity detail = liveActivityService.getOne(Condition.getQueryWrapper(liveActivity));
		return R.data(detail);
	}

	/**
	 * 分页 直播榜單活動
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "直播榜單活動", notes = "传入liveActivity")
	public R<IPage<LiveActivity>> list(@ApiIgnore @RequestParam Map<String, Object> liveActivity, Query query) {
		IPage<LiveActivity> pages = liveActivityService.page(Condition.getPage(query), Condition.getQueryWrapper(liveActivity, LiveActivity.class));
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播榜單活動
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveActivity")
	public R<IPage<LiveActivityVO>> page(LiveActivityVO liveActivity, Query query) {
		IPage<LiveActivityVO> pages = liveActivityService.selectLiveActivityPage(Condition.getPage(query), liveActivity);
		return R.data(pages);
	}

	/**
	 * 新增 直播榜單活動
	 */
	@CacheEvict(cacheNames = "LiveActivityListCache", key = "'enable'")
    @ApiLog("新增 直播榜單活動")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveActivity")
	public R save(@Valid @RequestBody LiveActivity liveActivity) {
		return R.status(liveActivityService.save(liveActivity));
	}

	/**
	 * 修改 直播榜單活動
	 */
	@Caching(evict = {
			@CacheEvict(cacheNames = "LiveActivityListCache", key = "'enable'"),
			@CacheEvict(cacheNames = "LiveActivityCache", key = "#liveActivity.id")
	})
    @ApiLog("修改 直播榜單活動")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveActivity")
	public R update(@Valid @RequestBody LiveActivity liveActivity) {
		return R.status(liveActivityService.updateById(liveActivity));
	}

	/**
	 * 新增或修改 直播榜單活動
	 */
	@Caching(evict = {
			@CacheEvict(cacheNames = "LiveActivityListCache", key = "'enable'"),
			@CacheEvict(cacheNames = "LiveActivityCache", key = "#liveActivity.id", condition = "#liveActivity.id != null")
	})
    @ApiLog("新增或修改 直播榜單活動")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveActivity")
	public R submit(@Valid @RequestBody LiveActivity liveActivity) {
		return R.status(liveActivityService.saveOrUpdate(liveActivity));
	}


	/**
	 * 删除 直播榜單活動
	 */
    @ApiLog("删除 直播榜單活動")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveActivityService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 直播榜單活動
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入liveActivity")
    public void export(LiveActivity liveActivity, HttpServletResponse response) {
        List<LiveActivityExcelVo> list = liveActivityService.exportLiveActivity(liveActivity);
        ExcelUtil.export(response, "直播榜單活動" + DateUtil.time(), "直播榜單活動", list, LiveActivityExcelVo.class);
    }

}
