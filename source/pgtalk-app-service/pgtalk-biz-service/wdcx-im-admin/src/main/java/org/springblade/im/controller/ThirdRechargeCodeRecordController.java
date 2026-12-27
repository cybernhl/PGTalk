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
import org.springblade.im.excel.ThirdRechargeCodeRecordExcelVo;
import org.springblade.im.service.IThirdRechargeCodeRecordService;
import org.springblade.im.third.entity.ThirdRechargeCodeRecord;
import org.springblade.im.third.vo.ThirdRechargeCodeRecordVO;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 儲值碼儲值記錄 控制器
 *
 * @author BladeX
 * @since 2022-10-20
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/thirdrechargecoderecord")
@Api(value = "儲值碼儲值記錄", tags = "儲值碼儲值記錄接口")
public class ThirdRechargeCodeRecordController extends BladeController {

	private final IThirdRechargeCodeRecordService thirdRechargeCodeRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入thirdRechargeCodeRecord")
	public R<ThirdRechargeCodeRecord> detail(ThirdRechargeCodeRecord thirdRechargeCodeRecord) {
		ThirdRechargeCodeRecord detail = thirdRechargeCodeRecordService.getOne(Condition.getQueryWrapper(thirdRechargeCodeRecord));
		return R.data(detail);
	}

	/**
	 * 分页 儲值碼儲值記錄
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "線下儲值記錄", notes = "传入thirdRechargeCodeRecord")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_dategt", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datelt", value = "结束时间", paramType = "query", dataType = "string"),
	})
	public R<IPage<ThirdRechargeCodeRecord>> list(@RequestParam Map<String, Object> thirdRechargeCodeRecord, Query query) {
		IPage<ThirdRechargeCodeRecord> pages = thirdRechargeCodeRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(thirdRechargeCodeRecord, ThirdRechargeCodeRecord.class).lambda().orderByDesc(ThirdRechargeCodeRecord::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 儲值碼儲值記錄
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入thirdRechargeCodeRecord")
	public R<IPage<ThirdRechargeCodeRecordVO>> page(ThirdRechargeCodeRecordVO thirdRechargeCodeRecord, Query query) {
		IPage<ThirdRechargeCodeRecordVO> pages = thirdRechargeCodeRecordService.selectThirdRechargeCodeRecordPage(Condition.getPage(query), thirdRechargeCodeRecord);
		return R.data(pages);
	}

	/**
	 * 新增 儲值碼儲值記錄
	 */
    @ApiLog("新增 儲值碼儲值記錄")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入thirdRechargeCodeRecord")
	public R save(@Valid @RequestBody ThirdRechargeCodeRecord thirdRechargeCodeRecord) {
		return R.status(thirdRechargeCodeRecordService.save(thirdRechargeCodeRecord));
	}

	/**
	 * 修改 儲值碼儲值記錄
	 */
    @ApiLog("修改 儲值碼儲值記錄")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入thirdRechargeCodeRecord")
	public R update(@Valid @RequestBody ThirdRechargeCodeRecord thirdRechargeCodeRecord) {
		return R.status(thirdRechargeCodeRecordService.updateById(thirdRechargeCodeRecord));
	}

	/**
	 * 新增或修改 儲值碼儲值記錄
	 */
    @ApiLog("新增或修改 儲值碼儲值記錄")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入thirdRechargeCodeRecord")
	public R submit(@Valid @RequestBody ThirdRechargeCodeRecord thirdRechargeCodeRecord) {
		return R.status(thirdRechargeCodeRecordService.saveOrUpdate(thirdRechargeCodeRecord));
	}


	/**
	 * 删除 儲值碼儲值記錄
	 */
    @ApiLog("删除 儲值碼儲值記錄")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(thirdRechargeCodeRecordService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 儲值碼儲值記錄
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入thirdRechargeCodeRecord")
    public void export(ThirdRechargeCodeRecord thirdRechargeCodeRecord, HttpServletResponse response) {
        List<ThirdRechargeCodeRecordExcelVo> list = thirdRechargeCodeRecordService.exportThirdRechargeCodeRecord(thirdRechargeCodeRecord);
        ExcelUtil.export(response, "儲值碼儲值記錄" + DateUtil.time(), "儲值碼儲值記錄", list, ThirdRechargeCodeRecordExcelVo.class);
    }

}
