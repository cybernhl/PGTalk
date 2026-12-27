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
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.RegisterActivitySmsRecords;
import org.springblade.im.activity.entity.RegisterActivitySmsRecordsDetail;
import org.springblade.im.activity.vo.RegisterActivitySmsRecordsDetailVO;
import org.springblade.im.excel.RegisterActivitySmsRecordsDetailExcelVo;
import org.springblade.im.excel.RegisterActivitySmsRecordsExcelVO;
import org.springblade.im.service.IRegisterActivitySmsRecordsDetailService;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 *  簡訊記錄詳情 控制器
 *
 * @author BladeX
 * @since 2021-09-24
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/registeractivitysmsrecordsdetail")
@Api(value = " 簡訊記錄詳情", tags = " 簡訊記錄詳情接口")
public class RegisterActivitySmsRecordsDetailController extends BladeController {

	private final IRegisterActivitySmsRecordsDetailService registerActivitySmsRecordsDetailService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入registerActivitySmsRecordsDetail")
	public R<RegisterActivitySmsRecordsDetail> detail(RegisterActivitySmsRecordsDetail registerActivitySmsRecordsDetail) {
		RegisterActivitySmsRecordsDetail detail = registerActivitySmsRecordsDetailService.getOne(Condition.getQueryWrapper(registerActivitySmsRecordsDetail));
		return R.data(detail);
	}

	/**
	 * 分页  簡訊記錄詳情
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入registerActivitySmsRecordsDetail")
	public R<IPage<RegisterActivitySmsRecordsDetail>> list(RegisterActivitySmsRecordsDetail registerActivitySmsRecordsDetail, Query query) {
		registerActivitySmsRecordsDetail.setStatus(1);
		IPage<RegisterActivitySmsRecordsDetail> pages = registerActivitySmsRecordsDetailService.page(Condition.getPage(query), Condition.getQueryWrapper(registerActivitySmsRecordsDetail));
		return R.data(pages);
	}

	/**
	 * 自定义分页  簡訊記錄詳情
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入registerActivitySmsRecordsDetail")
	public R<IPage<RegisterActivitySmsRecordsDetailVO>> page(RegisterActivitySmsRecordsDetailVO registerActivitySmsRecordsDetail, Query query) {
		IPage<RegisterActivitySmsRecordsDetailVO> pages = registerActivitySmsRecordsDetailService.selectRegisterActivitySmsRecordsDetailPage(Condition.getPage(query), registerActivitySmsRecordsDetail);
		return R.data(pages);
	}

	/**
	 * 新增  簡訊記錄詳情
	 */
    @ApiLog("新增  簡訊記錄詳情")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入registerActivitySmsRecordsDetail")
	public R save(@Valid @RequestBody RegisterActivitySmsRecordsDetail registerActivitySmsRecordsDetail) {
		return R.status(registerActivitySmsRecordsDetailService.save(registerActivitySmsRecordsDetail));
	}

	/**
	 * 修改  簡訊記錄詳情
	 */
    @ApiLog("修改  簡訊記錄詳情")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入registerActivitySmsRecordsDetail")
	public R update(@Valid @RequestBody RegisterActivitySmsRecordsDetail registerActivitySmsRecordsDetail) {
		return R.status(registerActivitySmsRecordsDetailService.updateById(registerActivitySmsRecordsDetail));
	}

	/**
	 * 新增或修改  簡訊記錄詳情
	 */
    @ApiLog("新增或修改  簡訊記錄詳情")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入registerActivitySmsRecordsDetail")
	public R submit(@Valid @RequestBody RegisterActivitySmsRecordsDetail registerActivitySmsRecordsDetail) {
		return R.status(registerActivitySmsRecordsDetailService.saveOrUpdate(registerActivitySmsRecordsDetail));
	}


	/**
	 * 删除  簡訊記錄詳情
	 */
    @ApiLog("删除  簡訊記錄詳情")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(registerActivitySmsRecordsDetailService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/export")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "导出簡訊記錄詳情", notes = "传入registerActivitySmsRecordsDetail")
	public void export(RegisterActivitySmsRecordsDetail registerActivitySmsRecordsDetail, HttpServletResponse response) throws ParseException {
		registerActivitySmsRecordsDetail.setStatus(1);
		List<RegisterActivitySmsRecordsDetail> details = registerActivitySmsRecordsDetailService.list(Condition.getQueryWrapper(registerActivitySmsRecordsDetail));

		List<RegisterActivitySmsRecordsDetailExcelVo> list = new ArrayList<>();
		for (RegisterActivitySmsRecordsDetail detail : details) {
			RegisterActivitySmsRecordsDetailExcelVo vo = new RegisterActivitySmsRecordsDetailExcelVo();
			BeanUtil.copyProperties(detail,vo);
			list.add(vo);
		}
		ExcelUtil.export(response, "簡訊記錄詳情" + DateUtil.time(), "簡訊記錄詳情", list, RegisterActivitySmsRecordsDetailExcelVo.class);
	}
}
