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
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.ConcertScheduleDTO;
import org.springblade.im.activity.entity.ConcertSchedule;
import org.springblade.im.activity.vo.ConcertScheduleVO;
import org.springblade.im.excel.ConcertScheduleExcelVo;
import org.springblade.im.service.IConcertScheduleService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 演唱會場次 控制器
 *
 * @author BladeX
 * @since 2022-03-21
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/concertschedule")
@Api(value = "演唱會場次", tags = "演唱會場次接口")
public class ConcertScheduleController extends BladeController {

	private final IConcertScheduleService concertScheduleService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入concertSchedule")
	public R<ConcertSchedule> detail(ConcertSchedule concertSchedule) {
		ConcertSchedule detail = concertScheduleService.getOne(Condition.getQueryWrapper(concertSchedule));
		return R.data(detail);
	}

	/**
	 * 分页 演唱會場次
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入concertSchedule")
	public R<IPage<ConcertSchedule>> list(ConcertSchedule concertSchedule, Query query) {
		IPage<ConcertSchedule> pages = concertScheduleService.page(Condition.getPage(query), Condition.getQueryWrapper(concertSchedule));
		return R.data(pages);
	}

	/**
	 * 自定义分页 演唱會場次
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入concertSchedule")
	public R<IPage<ConcertScheduleVO>> page(ConcertScheduleVO concertSchedule, Query query) {
		IPage<ConcertScheduleVO> pages = concertScheduleService.selectConcertSchedulePage(Condition.getPage(query), concertSchedule);
		return R.data(pages);
	}

	/**
	 * 新增 演唱會場次
	 */
    @ApiLog("新增 演唱會場次")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入concertSchedule")
	public R save(@Valid @RequestBody ConcertScheduleDTO scheduleDTO) {
		return R.status(concertScheduleService.save(scheduleDTO));
	}

	/**
	 * 修改 演唱會場次
	 */
    @ApiLog("修改 演唱會場次")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入concertSchedule")
	public R update(@Valid @RequestBody ConcertScheduleDTO scheduleDTO) {
		return R.status(concertScheduleService.updateById(scheduleDTO));
	}

	/**
	 * 新增或修改 演唱會場次
	 */
    @ApiLog("新增或修改 演唱會場次")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入concertSchedule")
	public R submit(@Valid @RequestBody ConcertScheduleDTO scheduleDTO) {
		return R.status(concertScheduleService.saveOrUpdate(scheduleDTO));
	}


	/**
	 * 删除 演唱會場次
	 */
	@CacheEvict(cacheNames = "ConcertScheduleDetailCache", key = "#id")
    @ApiLog("删除 演唱會場次")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入id,activityId")
	public R remove( @RequestParam String id,@RequestParam String activityId) {
		return R.status(concertScheduleService.delConcertSchedule(Func.toLong(id),Func.toLong(activityId)));
	}


    /**
     * 导出 演唱會場次
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入concertSchedule")
    public void export(ConcertSchedule concertSchedule, HttpServletResponse response) {
        List<ConcertScheduleExcelVo> list = concertScheduleService.exportConcertSchedule(concertSchedule);
        ExcelUtil.export(response, "演唱會場次" + DateUtil.time(), "演唱會場次", list, ConcertScheduleExcelVo.class);
    }

	/**
	 * 獲得場次信息
	 */
	@GetMapping("/getConcertScheduleList")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "獲得場次信息", notes = "传入concertSchedule")
	public R<List<ConcertSchedule>> detail(@RequestParam String activityId) {
		List<ConcertSchedule> concertScheduleList = concertScheduleService.getConcertScheduleList(Func.toLong(activityId));
		return R.data(concertScheduleList);
	}

}
