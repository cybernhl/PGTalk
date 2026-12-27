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
import org.springblade.im.excel.MovieExcelVo;
import org.springblade.im.movie.dto.MovieDTO;
import org.springblade.im.movie.entity.Movie;
import org.springblade.im.movie.vo.MovieVO;
import org.springblade.im.service.IMovieService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 影片 控制器
 *
 * @author BladeX
 * @since 2021-10-21
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/movie")
@Api(value = "影片", tags = "影片接口")
public class MovieController extends BladeController {

	private final IMovieService movieService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入movie")
	public R<MovieVO> detail(Movie movie) {
		MovieVO detail = movieService.detail(movie);
		return R.data(detail);
	}

	/**
	 * 分页 影片
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入movie")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "movieName_like", value = "影片名稱", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "isPay_equal", value = "付費類型", paramType = "query", dataType = "int"),
		@ApiImplicitParam(name = "status_equal", value = "狀態", paramType = "query", dataType = "int"),
		@ApiImplicitParam(name = "movieType_like", value = "影片類型", paramType = "query", dataType = "string")
	})
	public R<IPage<Movie>> list(@RequestParam Map<String, Object> movie, Query query) {
		IPage<Movie> pages = movieService.page(Condition.getPage(query), Condition.getQueryWrapper(movie, Movie.class).lambda().orderByDesc(Movie::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 新增 影片
	 */
    @ApiLog("新增 影片")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入movie")
	public R save(@Valid @RequestBody MovieDTO movie) {
		return R.status(movieService.saveMovie(movie));
	}

	/**
	 * 修改 影片
	 */
	@CacheEvict(cacheNames = "IndexModuleCache", key = "'movie'")
    @ApiLog("修改 影片")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入movie")
	public R update(@Valid @RequestBody MovieDTO movie) {
		return R.status(movieService.updateMovie(movie));
	}

	/**
	 * 新增或修改 影片
	 */
	@CacheEvict(cacheNames = "IndexModuleCache", key = "'movie'")
    @ApiLog("新增或修改 影片")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入movie")
	public R submit(@Valid @RequestBody MovieDTO movie) {
		return R.status(movieService.submitMovie(movie));
	}


	/**
	 * 删除 影片
	 */
    @ApiLog("删除 影片")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(movieService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 影片
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入movie")
    public void export(Movie movie, HttpServletResponse response) {
        List<MovieExcelVo> list = movieService.exportMovie(movie);
        ExcelUtil.export(response, "影片" + DateUtil.time(), "影片", list, MovieExcelVo.class);
    }


	/**
	 * 設置 主打影片
	 */
	@ApiLog("設置 主打影片")
	@PostMapping("/setIsGoodMovie")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "設置 主打影片", notes = "传入id isGood")
	public R setIsGoodMovie(@RequestParam Long id , Integer isGood) {
		return R.status(movieService.setIsGoodMovie(id, isGood));
	}
}
