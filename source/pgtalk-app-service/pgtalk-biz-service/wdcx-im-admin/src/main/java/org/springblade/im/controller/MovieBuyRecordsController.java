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
import org.springblade.im.excel.MovieBuyRecordsExcelVo;
import org.springblade.im.movie.entity.MovieBuyRecords;
import org.springblade.im.movie.vo.MovieBuyRecordsVO;
import org.springblade.im.service.IMovieBuyRecordsService;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 影片購買記錄 控制器
 *
 * @author BladeX
 * @since 2021-10-22
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/moviebuyrecords")
@Api(value = "影片購買記錄", tags = "影片購買記錄接口")
public class MovieBuyRecordsController extends BladeController {

	private final IMovieBuyRecordsService movieBuyRecordsService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入movieBuyRecords")
	public R<MovieBuyRecords> detail(MovieBuyRecords movieBuyRecords) {
		MovieBuyRecords detail = movieBuyRecordsService.getOne(Condition.getQueryWrapper(movieBuyRecords));
		return R.data(detail);
	}

	/**
	 * 分页 影片購買記錄
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入movieBuyRecords")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string",example = "2021-10-01 00:00:00"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string",example = "2021-10-01 00:00:00"),
		@ApiImplicitParam(name = "userId_equal", value = "用戶Id", paramType = "query", dataType = "string",example = "24604"),
		@ApiImplicitParam(name = "payType_equal", value = "支付類型", paramType = "query", dataType = "int",example = "0"),
		@ApiImplicitParam(name = "orderNo_like", value = "訂單號", paramType = "query", dataType = "string", example = "1453627818211860481"),
	})
	public R<IPage<MovieBuyRecords>> list(@ApiIgnore @RequestParam Map<String, Object> movieBuyRecords, Query query) {
		return R.data(movieBuyRecordsService.selectMovieBuyRecords(movieBuyRecords,query));
	}

	/**
	 * 自定义分页 影片購買記錄
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入movieBuyRecords")
	public R<IPage<MovieBuyRecordsVO>> page(MovieBuyRecordsVO movieBuyRecords, Query query) {
		IPage<MovieBuyRecordsVO> pages = movieBuyRecordsService.selectMovieBuyRecordsPage(Condition.getPage(query), movieBuyRecords);
		return R.data(pages);
	}

	/**
	 * 新增 影片購買記錄
	 */
    @ApiLog("新增 影片購買記錄")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入movieBuyRecords")
	public R save(@Valid @RequestBody MovieBuyRecords movieBuyRecords) {
		return R.status(movieBuyRecordsService.save(movieBuyRecords));
	}

	/**
	 * 修改 影片購買記錄
	 */
    @ApiLog("修改 影片購買記錄")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入movieBuyRecords")
	public R update(@Valid @RequestBody MovieBuyRecords movieBuyRecords) {
		return R.status(movieBuyRecordsService.updateById(movieBuyRecords));
	}

	/**
	 * 新增或修改 影片購買記錄
	 */
    @ApiLog("新增或修改 影片購買記錄")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入movieBuyRecords")
	public R submit(@Valid @RequestBody MovieBuyRecords movieBuyRecords) {
		return R.status(movieBuyRecordsService.saveOrUpdate(movieBuyRecords));
	}


	/**
	 * 删除 影片購買記錄
	 */
    @ApiLog("删除 影片購買記錄")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(movieBuyRecordsService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 影片購買記錄
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入movieBuyRecords")
    public void export(MovieBuyRecordsVO movieBuyRecords, HttpServletResponse response) {
        List<MovieBuyRecordsExcelVo> list = movieBuyRecordsService.exportMovieBuyRecords(movieBuyRecords);
        ExcelUtil.export(response, "影片購買記錄" + DateUtil.time(), "影片購買記錄", list, MovieBuyRecordsExcelVo.class);
    }

}
