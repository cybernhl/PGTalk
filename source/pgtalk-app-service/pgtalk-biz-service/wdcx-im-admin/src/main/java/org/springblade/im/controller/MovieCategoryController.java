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
import io.swagger.annotations.*;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.coupon.entity.Coupon;
import org.springblade.im.activity.entity.ConcertOrder;
import org.springblade.im.excel.MovieCategoryExcelVo;
import org.springblade.im.movie.dto.MovieCategoryDTO;
import org.springblade.im.movie.entity.MovieCategory;
import org.springblade.im.movie.vo.MovieCategoryVO;
import org.springblade.im.service.IMovieCategoryService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 電影分类表 控制器
 *
 * @author BladeX
 * @since 2022-03-08
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/moviecategory")
@Api(value = "電影分类表", tags = "電影分类表接口")
public class MovieCategoryController extends BladeController {

	private final IMovieCategoryService movieCategoryService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入movieCategory")
	public R<MovieCategory> detail(MovieCategory movieCategory) {
		MovieCategory detail = movieCategoryService.getOne(Condition.getQueryWrapper(movieCategory));
		return R.data(detail);
	}

	/**
	 * 分页 電影分类表
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入movieCategory")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "cateName_equal", value = "分類名稱", paramType = "query", dataType = "string"),
	})
	public R<IPage<MovieCategory>> list(@RequestParam Map<String, Object>movieCategory, Query query) {
		IPage<MovieCategory> pages = movieCategoryService.page(Condition.getPage(query),
			Condition.getQueryWrapper(movieCategory, MovieCategory.class).lambda().eq(MovieCategory::getPid,0).orderByDesc(MovieCategory::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 電影分类表
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入movieCategory")
	public R<IPage<MovieCategoryVO>> page(MovieCategoryVO movieCategory, Query query) {
		IPage<MovieCategoryVO> pages = movieCategoryService.selectMovieCategoryPage(Condition.getPage(query), movieCategory);
		return R.data(pages);
	}

	/**
	 * 新增 電影分类表
	 */
	@CacheEvict(cacheNames = "MovieCategoryTreeCache", key = "#movieCategory.type")
	@ApiLog("新增 電影分类表")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入movieCategory")
	public R save(@Valid @RequestBody MovieCategory movieCategory) {
		return R.status(movieCategoryService.save(movieCategory));
	}

	/**
	 * 修改 電影分类表
	 */
	@CacheEvict(cacheNames = "MovieCategoryTreeCache", key = "#movieCategory.type")
	@ApiLog("修改 電影分类表")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入movieCategory")
	public R update(@Valid @RequestBody MovieCategory movieCategory) {
		return R.status(movieCategoryService.updateById(movieCategory));
	}

	/**
	 * 新增或修改 電影分类表
	 */
	@CacheEvict(cacheNames = "MovieCategoryTreeCache", key = "#movieCategoryDTO.type")
	@ApiLog("新增或修改 電影分类表")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入movieCategory")
	public R submit(@Valid @RequestBody MovieCategoryDTO movieCategoryDTO) {
		return R.status(movieCategoryService.submitMovieCategory(movieCategoryDTO));
	}


	/**
	 * 删除 電影分类表
	 */
	@CacheEvict(cacheNames = "MovieCategoryTreeCache", key = "#type")
	@ApiLog("删除 電影分类表")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@RequestParam String id,@RequestParam String pid,@RequestParam String type) {
		return R.status(movieCategoryService.removeMovieCategory(id,pid,type));
	}


	/**
	 * 导出 電影分类表
	 */
	@GetMapping("/export")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "导出", notes = "传入movieCategory")
	public void export(MovieCategory movieCategory, HttpServletResponse response) {
		List<MovieCategoryExcelVo> list = movieCategoryService.exportMovieCategory(movieCategory);
		ExcelUtil.export(response, "電影分类表" + DateUtil.time(), "電影分类表", list, MovieCategoryExcelVo.class);
	}


	/**
	 * 電影二級分類表
	 */
	@CacheEvict(cacheNames = "MovieCategoryTreeCache", key = "#type")
	@ApiLog("電影 二級分類表")
	@PostMapping("/getSecondaryTable")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "獲取電影分類二級表", notes = "传入pid,type")
	public R getSecondaryMovieCategoryList(@RequestParam Long pid,@RequestParam Integer type) {
		List<MovieCategoryVO> list = movieCategoryService.getSecondaryMovieCategoryList(pid,type);
		return R.data(list);
	}
}
