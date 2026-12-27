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
import org.springblade.im.excel.MoviePraiseExcelVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.movie.entity.MoviePraise;
import org.springblade.im.movie.vo.MoviePraiseVO;
import org.springblade.im.service.IMoviePraiseService;
import org.springblade.core.boot.ctrl.BladeController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 影片点赞 控制器
 *
 * @author BladeX
 * @since 2022-10-27
 */
@RestController
@AllArgsConstructor
@RequestMapping("/moviepraise")
@Api(value = "影片点赞", tags = "影片点赞接口")
public class MoviePraiseController extends BladeController {

	private final IMoviePraiseService moviePraiseService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入moviePraise")
	public R<MoviePraise> detail(MoviePraise moviePraise) {
		MoviePraise detail = moviePraiseService.getOne(Condition.getQueryWrapper(moviePraise));
		return R.data(detail);
	}

	/**
	 * 分页 影片点赞
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入moviePraise")
	public R<IPage<MoviePraise>> list(MoviePraise moviePraise, Query query) {
		IPage<MoviePraise> pages = moviePraiseService.page(Condition.getPage(query), Condition.getQueryWrapper(moviePraise));
		return R.data(pages);
	}

	/**
	 * 自定义分页 影片点赞
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入moviePraise")
	public R<IPage<MoviePraiseVO>> page(MoviePraiseVO moviePraise, Query query) {
		IPage<MoviePraiseVO> pages = moviePraiseService.selectMoviePraisePage(Condition.getPage(query), moviePraise);
		return R.data(pages);
	}

	/**
	 * 新增 影片点赞
	 */
    @ApiLog("新增 影片点赞")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入moviePraise")
	public R save(@Valid @RequestBody MoviePraise moviePraise) {
		return R.status(moviePraiseService.save(moviePraise));
	}

	/**
	 * 修改 影片点赞
	 */
    @ApiLog("修改 影片点赞")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入moviePraise")
	public R update(@Valid @RequestBody MoviePraise moviePraise) {
		return R.status(moviePraiseService.updateById(moviePraise));
	}

	/**
	 * 新增或修改 影片点赞
	 */
    @ApiLog("新增或修改 影片点赞")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入moviePraise")
	public R submit(@Valid @RequestBody MoviePraise moviePraise) {
		return R.status(moviePraiseService.saveOrUpdate(moviePraise));
	}


	/**
	 * 删除 影片点赞
	 */
    @ApiLog("删除 影片点赞")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(moviePraiseService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 影片点赞
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入moviePraise")
    public void export(MoviePraise moviePraise, HttpServletResponse response) {
        List<MoviePraiseExcelVo> list = moviePraiseService.exportMoviePraise(moviePraise);
        ExcelUtil.export(response, "影片点赞" + DateUtil.time(), "影片点赞", list, MoviePraiseExcelVo.class);
    }

}
