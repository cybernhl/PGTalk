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
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.RegisterActivitySmsRecords;
import org.springblade.im.activity.vo.RegisterActivitySmsRecordsVO;
import org.springblade.im.excel.RegisterActivitySmsRecordsExcelVO;
import org.springblade.im.service.IRegisterActivitySmsRecordsService;
import org.springframework.beans.BeanUtils;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 簡訊記錄 控制器
 *
 * @author BladeX
 * @since 2021-09-24
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/registeractivitysmsrecords")
@Api(value = " 簡訊記錄", tags = " 簡訊記錄接口")
public class RegisterActivitySmsRecordsController extends BladeController {

	private final IRegisterActivitySmsRecordsService registerActivitySmsRecordsService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入registerActivitySmsRecords")
	public R<RegisterActivitySmsRecords> detail(RegisterActivitySmsRecords registerActivitySmsRecords) {
		RegisterActivitySmsRecords detail = registerActivitySmsRecordsService.getOne(Condition.getQueryWrapper(registerActivitySmsRecords));
		return R.data(detail);
	}

	/**
	 * 分页  簡訊記錄
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入registerActivitySmsRecords")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "name", value = "名称", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_gt", value = "开始时间", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "createTime_lt", value = "结束时间", paramType = "query", dataType = "long"),
	})
	public R<IPage<RegisterActivitySmsRecords>> list(@ApiIgnore @RequestParam Map<String, Object> registerActivitySmsRecords, Query query) {
		IPage<RegisterActivitySmsRecords> pages = registerActivitySmsRecordsService.page(Condition.getPage(query),
			Condition.getQueryWrapper(registerActivitySmsRecords, RegisterActivitySmsRecords.class).lambda().orderByDesc(RegisterActivitySmsRecords::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页  簡訊記錄
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入registerActivitySmsRecords")
	public R<IPage<RegisterActivitySmsRecordsVO>> page(RegisterActivitySmsRecordsVO registerActivitySmsRecords, Query query) {
		IPage<RegisterActivitySmsRecordsVO> pages = registerActivitySmsRecordsService.selectRegisterActivitySmsRecordsPage(Condition.getPage(query), registerActivitySmsRecords);
		return R.data(pages);
	}

	/**
	 * 新增  簡訊記錄
	 */
	@ApiLog("新增  簡訊記錄")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入registerActivitySmsRecords")
	public R save(@Valid @RequestBody RegisterActivitySmsRecords registerActivitySmsRecords) {
		return R.status(registerActivitySmsRecordsService.save(registerActivitySmsRecords));
	}

	/**
	 * 修改  簡訊記錄
	 */
	@ApiLog("修改  簡訊記錄")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入registerActivitySmsRecords")
	public R update(@Valid @RequestBody RegisterActivitySmsRecords registerActivitySmsRecords) {
		return R.status(registerActivitySmsRecordsService.updateById(registerActivitySmsRecords));
	}

	/**
	 * 新增或修改  簡訊記錄
	 */
	@ApiLog("新增或修改  簡訊記錄")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入registerActivitySmsRecords")
	public R submit(@Valid @RequestBody RegisterActivitySmsRecords registerActivitySmsRecords) {
		return R.status(registerActivitySmsRecordsService.saveOrUpdate(registerActivitySmsRecords));
	}


	/**
	 * 删除  簡訊記錄
	 */
	@ApiLog("删除  簡訊記錄")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(registerActivitySmsRecordsService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/export")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "导出簡訊記錄", notes = "传入registerActivitySmsRecords")
	public void export(@ApiIgnore @RequestParam Map<String, Object> registerActivitySmsRecords, HttpServletResponse response) throws ParseException {
		List<RegisterActivitySmsRecords> recordsList = registerActivitySmsRecordsService.list(
			Condition.getQueryWrapper(registerActivitySmsRecords, RegisterActivitySmsRecords.class).lambda().orderByDesc(RegisterActivitySmsRecords::getCreateTime));

		List<RegisterActivitySmsRecordsExcelVO> list = new ArrayList<>();
		for (RegisterActivitySmsRecords smsRecords : recordsList) {
			RegisterActivitySmsRecordsExcelVO vo = new RegisterActivitySmsRecordsExcelVO();
			BeanUtil.copyProperties(smsRecords,vo);
			list.add(vo);
		}
		ExcelUtil.export(response, "簡訊記錄" + DateUtil.time(), "簡訊記錄", list, RegisterActivitySmsRecordsExcelVO.class);
	}
}
