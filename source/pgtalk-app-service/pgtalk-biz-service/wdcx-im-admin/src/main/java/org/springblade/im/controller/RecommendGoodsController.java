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
import org.springblade.im.activity.entity.RecommendGoods;
import org.springblade.im.service.IRecommendGoodsService;
import org.springblade.im.activity.vo.RecommendGoodsVO;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.Map;

/**
 * 推荐商品 控制器
 *
 * @author BladeX
 * @since 2021-05-10
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/recommendgoods")
@Api(value = "推荐商品", tags = "推荐商品接口")
public class RecommendGoodsController extends BladeController {

	private final IRecommendGoodsService recommendGoodsService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入recommendGoods")
	public R<RecommendGoods> detail(RecommendGoods recommendGoods) {
		RecommendGoods detail = recommendGoodsService.getOne(Condition.getQueryWrapper(recommendGoods));
		return R.data(detail);
	}

	/**
	 * 分页 推荐商品
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "推荐商品", notes = "传入recommendGoods")
	public R<IPage<RecommendGoods>> list(@ApiIgnore @RequestParam Map<String, Object> recommendGoods, Query query) {
		IPage<RecommendGoods> pages = recommendGoodsService.page(Condition.getPage(query), Condition.getQueryWrapper(recommendGoods, RecommendGoods.class).lambda().orderByAsc(RecommendGoods::getSort));
		return R.data(pages);
	}

	/**
	 * 自定义分页 推荐商品
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入recommendGoods")
	public R<IPage<RecommendGoodsVO>> page(RecommendGoodsVO recommendGoods, Query query) {
		IPage<RecommendGoodsVO> pages = recommendGoodsService.selectRecommendGoodsPage(Condition.getPage(query), recommendGoods);
		return R.data(pages);
	}

	/**
	 * 新增 推荐商品
	 */
    @ApiLog("新增 推荐商品")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入recommendGoods")
	public R save(@Valid @RequestBody RecommendGoods recommendGoods) {
		return R.status(recommendGoodsService.save(recommendGoods));
	}

	/**
	 * 修改 推荐商品
	 */
    @ApiLog("修改 推荐商品")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入recommendGoods")
	public R update(@Valid @RequestBody RecommendGoods recommendGoods) {
		return R.status(recommendGoodsService.updateById(recommendGoods));
	}

	/**
	 * 新增或修改 推荐商品
	 */
    @ApiLog("新增或修改 推荐商品")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入recommendGoods")
	public R submit(@Valid @RequestBody RecommendGoods recommendGoods) {
		return R.status(recommendGoodsService.saveOrUpdate(recommendGoods));
	}


	/**
	 * 删除 推荐商品
	 */
    @ApiLog("删除 推荐商品")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(recommendGoodsService.removeByIds(Func.toLongList(ids)));
	}


}
