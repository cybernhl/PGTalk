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
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.live.entity.LiveMute;
import org.springblade.im.live.vo.LiveMuteVO;
import org.springblade.im.service.ILiveMuteService;
import org.springblade.core.boot.ctrl.BladeController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.Map;

/**
 * 直播禁言 控制器
 *
 * @author BladeX
 * @since 2021-01-19
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/livemute")
@Api(value = "直播禁言", tags = "直播禁言接口")
public class LiveMuteController extends BladeController {

	private final ILiveMuteService liveMuteService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveMute")
	public R<LiveMute> detail(LiveMute liveMute) {
		LiveMute detail = liveMuteService.getOne(Condition.getQueryWrapper(liveMute));
		return R.data(detail);
	}

	/**
	 * 分页 直播禁言
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入liveMute")
	public R<IPage<LiveMute>> list(LiveMute liveMute, Query query) {
		IPage<LiveMute> pages = liveMuteService.page(Condition.getPage(query), Condition.getQueryWrapper(liveMute).orderByDesc("id"));
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播禁言
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "直播禁言列表", notes = "传入liveMute")
	public R<IPage<LiveMuteVO>> page(@ApiIgnore @RequestParam Map<String, Object> liveMute, Query query) {
		IPage<LiveMuteVO> pages = liveMuteService.selectLiveMutePage(Condition.getPage(query), liveMute);
		return R.data(pages);
	}

	/**
	 * 新增 直播禁言
	 */
    @ApiLog("新增 直播禁言")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveMute")
	public R save(@Valid @RequestBody LiveMute liveMute) {
		return R.status(liveMuteService.save(liveMute));
	}

	/**
	 * 修改 直播禁言
	 */
    @ApiLog("修改 直播禁言")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveMute")
	public R update(@Valid @RequestBody LiveMute liveMute) {
		return R.status(liveMuteService.updateById(liveMute));
	}

	/**
	 * 新增或修改 直播禁言
	 */
    @ApiLog("新增或修改 直播禁言")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveMute")
	public R submit(@Valid @RequestBody LiveMute liveMute) {
		return R.status(liveMuteService.saveOrUpdate(liveMute));
	}


	/**
	 * 删除 直播禁言
	 */
    @ApiLog("删除 直播禁言")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveMuteService.removeLiveMuteByIds(ids));
	}
}
