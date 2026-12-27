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
import org.springblade.im.activity.dto.PopularizeRecordsDTO;
import org.springblade.im.activity.entity.PopularizeRecords;
import org.springblade.im.activity.vo.PopularizeRecordsVO;
import org.springblade.im.service.IPopularizeRecordsService;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

/**
 * 控制器
 *
 * @author BladeX
 * @since 2021-06-02
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/popularizerecords")
@Api(value = "推广记录", tags = "推广记录接口")
public class PopularizeRecordsController extends BladeController {

	private final IPopularizeRecordsService popularizeRecordsService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入popularizeRecords")
	public R<PopularizeRecords> detail(PopularizeRecords popularizeRecords) {
		PopularizeRecords detail = popularizeRecordsService.getOne(Condition.getQueryWrapper(popularizeRecords));
		return R.data(detail);
	}

	/**
	 * 分页
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入popularizeRecords")
	public R<IPage<PopularizeRecords>> list(PopularizeRecords popularizeRecords, Query query) {
		IPage<PopularizeRecords> pages = popularizeRecordsService.page(Condition.getPage(query), Condition.getQueryWrapper(popularizeRecords));
		return R.data(pages);
	}

	/**
	 * 自定义分页
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入popularizeRecords")
	public R<IPage<PopularizeRecordsVO>> page(PopularizeRecordsDTO popularizeRecords, Query query) {
		IPage<PopularizeRecordsVO> pages = popularizeRecordsService.selectPopularizeRecordsPage(Condition.getPage(query), popularizeRecords);
		return R.data(pages);
	}

	/**
	 * 新增
	 */
	@ApiLog("新增 推广记录")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入popularizeRecords")
	public R save(@Valid @RequestBody PopularizeRecords popularizeRecords) {
		return R.status(popularizeRecordsService.save(popularizeRecords));
	}

	/**
	 * 修改
	 */
	@ApiLog("修改 推广记录")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入popularizeRecords")
	public R update(@Valid @RequestBody PopularizeRecords popularizeRecords) {
		return R.status(popularizeRecordsService.updateById(popularizeRecords));
	}

	/**
	 * 新增或修改
	 */
	@ApiLog("新增或修改 推广记录")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入popularizeRecords")
	public R submit(@Valid @RequestBody PopularizeRecords popularizeRecords) {
		return R.status(popularizeRecordsService.saveOrUpdate(popularizeRecords));
	}


	/**
	 * 删除
	 */
	@ApiLog("删除 推广记录")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(popularizeRecordsService.removeByIds(Func.toLongList(ids)));
	}

	@ApiLog("修復推廣記錄")
	@GetMapping("/repair")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "修復推廣記錄", notes = "传入time")
	public R repair(@RequestParam String time) {
		popularizeRecordsService.repairPopularizeRecord(time);
		return R.status(true);
	}

	@ApiLog("修復鐵粉進群記錄")
	@GetMapping("/repairPopularizeJoinGroup")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "修復鐵粉進群記錄", notes = "传入time: 2022-04-22~2022-04-23")
	public R repairPopularizeJoinGroup(@RequestParam String date) {
		popularizeRecordsService.repairPopularizeJoinGroup(date);
		return R.status(true);
	}

}
