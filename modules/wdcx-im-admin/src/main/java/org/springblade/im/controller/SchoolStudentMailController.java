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
import org.springblade.im.model.excel.SchoolStudentMailImportExcelVo;
import org.springframework.web.bind.annotation.*;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.im.excel.SchoolStudentMailExcelVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.activity.entity.SchoolStudentMail;
import org.springblade.im.activity.vo.SchoolStudentMailVO;
import org.springblade.im.service.ISchoolStudentMailService;
import org.springblade.core.boot.ctrl.BladeController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

/**
 * 校園學生會員郵箱 控制器
 *
 * @author BladeX
 * @since 2022-02-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/schoolstudentmail")
@Api(value = "校園學生會員郵箱", tags = "校園學生會員郵箱接口")
public class SchoolStudentMailController extends BladeController {

	private final ISchoolStudentMailService schoolStudentMailService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入schoolStudentMail")
	public R<SchoolStudentMail> detail(SchoolStudentMail schoolStudentMail) {
		SchoolStudentMail detail = schoolStudentMailService.getOne(Condition.getQueryWrapper(schoolStudentMail));
		return R.data(detail);
	}

	/**
	 * 分页 校園學生會員郵箱
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入schoolStudentMail")
	public R<IPage<SchoolStudentMail>> list(SchoolStudentMail schoolStudentMail, Query query) {
		IPage<SchoolStudentMail> pages = schoolStudentMailService.page(Condition.getPage(query), Condition.getQueryWrapper(schoolStudentMail));
		return R.data(pages);
	}

	/**
	 * 自定义分页 校園學生會員郵箱
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入schoolStudentMail")
	public R<IPage<SchoolStudentMailVO>> page(SchoolStudentMailVO schoolStudentMail, Query query) {
		IPage<SchoolStudentMailVO> pages = schoolStudentMailService.selectSchoolStudentMailPage(Condition.getPage(query), schoolStudentMail);
		return R.data(pages);
	}

	/**
	 * 新增 校園學生會員郵箱
	 */
    @ApiLog("新增 校園學生會員郵箱")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入schoolStudentMail")
	public R save(@Valid @RequestBody SchoolStudentMail schoolStudentMail) {
		return R.status(schoolStudentMailService.save(schoolStudentMail));
	}

	/**
	 * 修改 校園學生會員郵箱
	 */
    @ApiLog("修改 校園學生會員郵箱")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入schoolStudentMail")
	public R update(@Valid @RequestBody SchoolStudentMail schoolStudentMail) {
		return R.status(schoolStudentMailService.updateById(schoolStudentMail));
	}

	/**
	 * 新增或修改 校園學生會員郵箱
	 */
    @ApiLog("新增或修改 校園學生會員郵箱")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入schoolStudentMail")
	public R submit(@Valid @RequestBody SchoolStudentMail schoolStudentMail) {
		return R.status(schoolStudentMailService.saveOrUpdate(schoolStudentMail));
	}


	/**
	 * 删除 校園學生會員郵箱
	 */
    @ApiLog("删除 校園學生會員郵箱")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(schoolStudentMailService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 校園學生會員郵箱
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入schoolStudentMail")
    public void export(SchoolStudentMail schoolStudentMail, HttpServletResponse response) {
        List<SchoolStudentMailExcelVo> list = schoolStudentMailService.exportSchoolStudentMail(schoolStudentMail);
        ExcelUtil.export(response, "校園學生會員郵箱" + DateUtil.time(), "校園學生會員郵箱", list, SchoolStudentMailExcelVo.class);
    }

	/**
	 * 導入 校園學生會員郵箱
	 * @param file
	 * @return
	 */
	@PostMapping("/import")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "导入", notes = "传入excel")
	public R importSchoolStudentMail(MultipartFile file) {
		List<SchoolStudentMailImportExcelVo> excelVos = ExcelUtil.read(file, SchoolStudentMailImportExcelVo.class);
		return schoolStudentMailService.importSchoolStudentMail(excelVos);
	}

	/**
	 * 导出模板
	 */
	@GetMapping("/exportTemplate")
	@ApiOperationSupport(order = 11)
	@ApiOperation(value = "导出模板")
	public void exportUser(HttpServletResponse response) {
		List<SchoolStudentMailImportExcelVo> list = new ArrayList<>();
		ExcelUtil.export(response, "校園學生會員郵箱模板", "校園學生會員郵箱表", list, SchoolStudentMailImportExcelVo.class);
	}
}
