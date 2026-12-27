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
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.live.entity.LiveClassify;
import org.springblade.im.live.vo.LiveClassifyVO;
import org.springblade.im.service.ILiveClassifyService;
import org.springblade.core.boot.ctrl.BladeController;

/**
 * 直播分类 控制器
 *
 * @author BladeX
 * @since 2021-01-18
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/liveclassify")
@Api(value = "直播分类", tags = "直播分类接口")
public class LiveClassifyController extends BladeController {

	private final ILiveClassifyService liveClassifyService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveClassify")
	public R<LiveClassify> detail(LiveClassify liveClassify) {
		LiveClassify detail = liveClassifyService.getOne(Condition.getQueryWrapper(liveClassify));
		return R.data(detail);
	}

	/**
	 * 分页 直播分类
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "直播分类", notes = "传入liveClassify")
	public R<IPage<LiveClassify>> list(LiveClassify liveClassify, Query query) {
		IPage<LiveClassify> pages = liveClassifyService.page(Condition.getPage(query),
			Condition.getQueryWrapper(liveClassify).lambda().orderByAsc(LiveClassify::getSort));
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播分类
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveClassify")
	public R<IPage<LiveClassifyVO>> page(LiveClassifyVO liveClassify, Query query) {
		IPage<LiveClassifyVO> pages = liveClassifyService.selectLiveClassifyPage(Condition.getPage(query), liveClassify);
		return R.data(pages);
	}

	/**
	 * 新增 直播分类
	 */
    @ApiLog("新增 直播分类")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveClassify")
	public R save(@Valid @RequestBody LiveClassify liveClassify) {
		return R.status(liveClassifyService.save(liveClassify));
	}

	/**
	 * 修改 直播分类
	 */
    @ApiLog("修改 直播分类")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveClassify")
	public R update(@Valid @RequestBody LiveClassify liveClassify) {
		return R.status(liveClassifyService.updateById(liveClassify));
	}

	/**
	 * 新增或修改 直播分类
	 */
    @ApiLog("新增或修改 直播分类")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveClassify")
	public R submit(@Valid @RequestBody LiveClassify liveClassify) {
		liveClassify.setOperator(AuthUtil.getUserName());
		return R.status(liveClassifyService.saveOrUpdate(liveClassify));
	}


	/**
	 * 删除 直播分类
	 */
    @ApiLog("删除 直播分类")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveClassifyService.removeByIds(Func.toLongList(ids)));
	}


}
