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
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.feed.entity.RecommendUser;
import org.springblade.im.feed.vo.RecommendUserVO;
import org.springblade.im.service.IRecommendUserService;
import org.springblade.core.boot.ctrl.BladeController;

/**
 * 名人堂 控制器
 *
 * @author BladeX
 * @since 2021-04-15
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/recommenduser")
@Api(value = "名人堂", tags = "名人堂接口")
public class RecommendUserController extends BladeController {

	private final IRecommendUserService recommendUserService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入recommendUser")
	public R<RecommendUser> detail(RecommendUserVO recommendUser) {
		RecommendUser detail = recommendUserService.selectRecommendUserOne(recommendUser);
		return R.data(detail);
	}

	/**
	 * 分页 名人堂
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入recommendUser")
	public R<IPage<RecommendUser>> list(RecommendUser recommendUser, Query query) {
		IPage<RecommendUser> pages = recommendUserService.page(Condition.getPage(query), Condition.getQueryWrapper(recommendUser));
		return R.data(pages);
	}

	/**
	 * 自定义分页 名人堂
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入recommendUser")
	public R<IPage<RecommendUserVO>> page(RecommendUserVO recommendUser, Query query) {
		IPage<RecommendUserVO> pages = recommendUserService.selectRecommendUserPage(Condition.getPage(query), recommendUser);
		return R.data(pages);
	}

	/**
	 * 新增 名人堂
	 */
    @ApiLog("新增 名人堂")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入recommendUser")
	public R save(@Valid @RequestBody RecommendUser recommendUser) {
		return R.status(recommendUserService.saveUser(recommendUser));
	}

	/**
	 * 修改 名人堂
	 */
    @ApiLog("修改 名人堂")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入recommendUser")
	public R update(@Valid @RequestBody RecommendUser recommendUser) {
		return R.status(recommendUserService.updateById(recommendUser));
	}

	/**
	 * 新增或修改 名人堂
	 */
    @ApiLog("新增或修改 名人堂")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入recommendUser")
	public R submit(@Valid @RequestBody RecommendUser recommendUser) {
		return R.status(recommendUserService.saveOrUpdateUser(recommendUser));
	}


	/**
	 * 删除 名人堂
	 */
    @ApiLog("删除 名人堂")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(recommendUserService.removeByIds(Func.toLongList(ids)));
	}


}
