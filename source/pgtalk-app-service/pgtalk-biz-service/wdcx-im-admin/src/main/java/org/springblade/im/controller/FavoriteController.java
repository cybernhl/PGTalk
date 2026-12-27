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
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.user.entity.Favorite;
import org.springblade.im.service.IFavoriteService;
import org.springblade.im.user.vo.FavoriteVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 收藏 控制器
 *
 * @author BladeX
 * @since 2020-07-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/favorite")
@Api(value = "收藏", tags = "收藏接口")
public class FavoriteController extends BladeController {

	private final IFavoriteService favoriteService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入favorite")
	public R<Favorite> detail(Favorite favorite) {
		Favorite detail = favoriteService.getOne(Condition.getQueryWrapper(favorite));
		return R.data(detail);
	}

	/**
	 * 分页 收藏
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入favorite")
	public R<IPage<Favorite>> list(Favorite favorite, Query query) {
		IPage<Favorite> pages = favoriteService.page(Condition.getPage(query), Condition.getQueryWrapper(favorite));
		return R.data(pages);
	}

	/**
	 * 自定义分页 收藏
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入favorite")
	public R<IPage<FavoriteVO>> page(FavoriteVO favorite, Query query) {
		IPage<FavoriteVO> pages = favoriteService.selectFavoritePage(Condition.getPage(query), favorite);
		return R.data(pages);
	}

	/**
	 * 新增 收藏
	 */
    @ApiLog("新增 收藏")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入favorite")
	public R save(@Valid @RequestBody Favorite favorite) {
		return R.status(favoriteService.save(favorite));
	}

	/**
	 * 修改 收藏
	 */
    @ApiLog("修改 收藏")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入favorite")
	public R update(@Valid @RequestBody Favorite favorite) {
		return R.status(favoriteService.updateById(favorite));
	}

	/**
	 * 新增或修改 收藏
	 */
    @ApiLog("新增或修改 收藏")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入favorite")
	public R submit(@Valid @RequestBody Favorite favorite) {
		return R.status(favoriteService.saveOrUpdate(favorite));
	}


	/**
	 * 删除 收藏
	 */
    @ApiLog("删除 收藏")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(favoriteService.removeByIds(Func.toLongList(ids)));
	}


}
