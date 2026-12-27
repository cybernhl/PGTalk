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
import org.springblade.im.movie.entity.MovieWatchRecords;
import org.springblade.im.movie.vo.MovieWatchRecordsVO;
import org.springframework.web.bind.annotation.*;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.im.excel.MovieWatchRecordsExcelVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.service.IMovieWatchRecordsService;
import org.springblade.core.boot.ctrl.BladeController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 影片觀看記錄 控制器
 *
 * @author BladeX
 * @since 2021-10-22
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/moviewatchrecords")
@Api(value = "影片觀看記錄", tags = "影片觀看記錄接口")
public class MovieWatchRecordsController extends BladeController {

	private final IMovieWatchRecordsService movieWatchRecordsService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入movieWatchRecords")
	public R<MovieWatchRecords> detail(MovieWatchRecords movieWatchRecords) {
		MovieWatchRecords detail = movieWatchRecordsService.getOne(Condition.getQueryWrapper(movieWatchRecords));
		return R.data(detail);
	}

	/**
	 * 分页 影片觀看記錄
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入movieWatchRecords")
	public R<IPage<MovieWatchRecords>> list(MovieWatchRecords movieWatchRecords, Query query) {
		IPage<MovieWatchRecords> pages = movieWatchRecordsService.page(Condition.getPage(query), Condition.getQueryWrapper(movieWatchRecords));
		return R.data(pages);
	}

	/**
	 * 自定义分页 影片觀看記錄
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入movieWatchRecords")
	public R<IPage<MovieWatchRecordsVO>> page(MovieWatchRecordsVO movieWatchRecords, Query query) {
		IPage<MovieWatchRecordsVO> pages = movieWatchRecordsService.selectMovieWatchRecordsPage(Condition.getPage(query), movieWatchRecords);
		return R.data(pages);
	}

	/**
	 * 新增 影片觀看記錄
	 */
    @ApiLog("新增 影片觀看記錄")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入movieWatchRecords")
	public R save(@Valid @RequestBody MovieWatchRecords movieWatchRecords) {
		return R.status(movieWatchRecordsService.save(movieWatchRecords));
	}

	/**
	 * 修改 影片觀看記錄
	 */
    @ApiLog("修改 影片觀看記錄")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入movieWatchRecords")
	public R update(@Valid @RequestBody MovieWatchRecords movieWatchRecords) {
		return R.status(movieWatchRecordsService.updateById(movieWatchRecords));
	}

	/**
	 * 新增或修改 影片觀看記錄
	 */
    @ApiLog("新增或修改 影片觀看記錄")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入movieWatchRecords")
	public R submit(@Valid @RequestBody MovieWatchRecords movieWatchRecords) {
		return R.status(movieWatchRecordsService.saveOrUpdate(movieWatchRecords));
	}


	/**
	 * 删除 影片觀看記錄
	 */
    @ApiLog("删除 影片觀看記錄")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(movieWatchRecordsService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 影片觀看記錄
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入movieWatchRecords")
    public void export(MovieWatchRecords movieWatchRecords, HttpServletResponse response) {
        List<MovieWatchRecordsExcelVo> list = movieWatchRecordsService.exportMovieWatchRecords(movieWatchRecords);
        ExcelUtil.export(response, "影片觀看記錄" + DateUtil.time(), "影片觀看記錄", list, MovieWatchRecordsExcelVo.class);
    }

}
