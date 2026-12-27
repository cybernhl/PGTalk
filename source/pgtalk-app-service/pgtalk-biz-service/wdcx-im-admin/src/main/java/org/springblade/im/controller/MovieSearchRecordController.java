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
import org.springblade.im.excel.MovieSearchRecordExcelVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.movie.entity.MovieSearchRecord;
import org.springblade.im.movie.vo.MovieSearchRecordVO;
import org.springblade.im.service.IMovieSearchRecordService;
import org.springblade.core.boot.ctrl.BladeController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 影片搜索記錄 控制器
 *
 * @author BladeX
 * @since 2022-07-21
 */
@RestController
@AllArgsConstructor
@RequestMapping("/moviesearchrecord")
@Api(value = "影片搜索記錄", tags = "影片搜索記錄接口")
public class MovieSearchRecordController extends BladeController {

	private final IMovieSearchRecordService movieSearchRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入movieSearchRecord")
	public R<MovieSearchRecord> detail(MovieSearchRecord movieSearchRecord) {
		MovieSearchRecord detail = movieSearchRecordService.getOne(Condition.getQueryWrapper(movieSearchRecord));
		return R.data(detail);
	}

	/**
	 * 分页 影片搜索記錄
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入movieSearchRecord")
	public R<IPage<MovieSearchRecord>> list(MovieSearchRecord movieSearchRecord, Query query) {
		IPage<MovieSearchRecord> pages = movieSearchRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(movieSearchRecord));
		return R.data(pages);
	}

	/**
	 * 自定义分页 影片搜索記錄
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入movieSearchRecord")
	public R<IPage<MovieSearchRecordVO>> page(MovieSearchRecordVO movieSearchRecord, Query query) {
		IPage<MovieSearchRecordVO> pages = movieSearchRecordService.selectMovieSearchRecordPage(Condition.getPage(query), movieSearchRecord);
		return R.data(pages);
	}

	/**
	 * 新增 影片搜索記錄
	 */
    @ApiLog("新增 影片搜索記錄")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入movieSearchRecord")
	public R save(@Valid @RequestBody MovieSearchRecord movieSearchRecord) {
		return R.status(movieSearchRecordService.save(movieSearchRecord));
	}

	/**
	 * 修改 影片搜索記錄
	 */
    @ApiLog("修改 影片搜索記錄")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入movieSearchRecord")
	public R update(@Valid @RequestBody MovieSearchRecord movieSearchRecord) {
		return R.status(movieSearchRecordService.updateById(movieSearchRecord));
	}

	/**
	 * 新增或修改 影片搜索記錄
	 */
    @ApiLog("新增或修改 影片搜索記錄")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入movieSearchRecord")
	public R submit(@Valid @RequestBody MovieSearchRecord movieSearchRecord) {
		return R.status(movieSearchRecordService.saveOrUpdate(movieSearchRecord));
	}


	/**
	 * 删除 影片搜索記錄
	 */
    @ApiLog("删除 影片搜索記錄")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(movieSearchRecordService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 影片搜索記錄
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入movieSearchRecord")
    public void export(MovieSearchRecord movieSearchRecord, HttpServletResponse response) {
        List<MovieSearchRecordExcelVo> list = movieSearchRecordService.exportMovieSearchRecord(movieSearchRecord);
        ExcelUtil.export(response, "影片搜索記錄" + DateUtil.time(), "影片搜索記錄", list, MovieSearchRecordExcelVo.class);
    }

}
