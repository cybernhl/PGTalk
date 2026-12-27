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
import org.springblade.im.excel.MovieCommentExcelVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.movie.entity.MovieComment;
import org.springblade.im.movie.vo.MovieCommentVO;
import org.springblade.im.service.IMovieCommentService;
import org.springblade.core.boot.ctrl.BladeController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 影片評論表 控制器
 *
 * @author BladeX
 * @since 2022-10-27
 */
@RestController
@AllArgsConstructor
@RequestMapping("/moviecomment")
@Api(value = "影片評論表", tags = "影片評論表接口")
public class MovieCommentController extends BladeController {

	private final IMovieCommentService movieCommentService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入movieComment")
	public R<MovieComment> detail(MovieComment movieComment) {
		MovieComment detail = movieCommentService.getOne(Condition.getQueryWrapper(movieComment));
		return R.data(detail);
	}

	/**
	 * 分页 影片評論表
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入movieComment")
	public R<IPage<MovieComment>> list(MovieComment movieComment, Query query) {
		IPage<MovieComment> pages = movieCommentService.page(Condition.getPage(query), Condition.getQueryWrapper(movieComment));
		return R.data(pages);
	}

	/**
	 * 自定义分页 影片評論表
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入movieComment")
	public R<IPage<MovieCommentVO>> page(MovieCommentVO movieComment, Query query) {
		IPage<MovieCommentVO> pages = movieCommentService.selectMovieCommentPage(Condition.getPage(query), movieComment);
		return R.data(pages);
	}

	/**
	 * 新增 影片評論表
	 */
    @ApiLog("新增 影片評論表")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入movieComment")
	public R save(@Valid @RequestBody MovieComment movieComment) {
		return R.status(movieCommentService.save(movieComment));
	}

	/**
	 * 修改 影片評論表
	 */
    @ApiLog("修改 影片評論表")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入movieComment")
	public R update(@Valid @RequestBody MovieComment movieComment) {
		return R.status(movieCommentService.updateById(movieComment));
	}

	/**
	 * 新增或修改 影片評論表
	 */
    @ApiLog("新增或修改 影片評論表")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入movieComment")
	public R submit(@Valid @RequestBody MovieComment movieComment) {
		return R.status(movieCommentService.saveOrUpdate(movieComment));
	}


	/**
	 * 删除 影片評論表
	 */
    @ApiLog("删除 影片評論表")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(movieCommentService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 影片評論表
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入movieComment")
    public void export(MovieComment movieComment, HttpServletResponse response) {
        List<MovieCommentExcelVo> list = movieCommentService.exportMovieComment(movieComment);
        ExcelUtil.export(response, "影片評論表" + DateUtil.time(), "影片評論表", list, MovieCommentExcelVo.class);
    }

}
