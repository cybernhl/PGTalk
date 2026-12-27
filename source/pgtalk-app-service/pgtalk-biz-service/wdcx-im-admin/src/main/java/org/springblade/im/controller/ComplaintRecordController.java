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

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
import org.springblade.im.operation.dto.ComplaintRecordDTO;
import org.springblade.im.operation.entity.ComplaintRecord;
import org.springblade.im.service.IComplaintRecordService;
import org.springblade.im.operation.vo.ComplaintRecordVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 投诉记录 控制器
 *
 * @author BladeX
 * @since 2020-08-20
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/complaintrecord")
@Api(value = "投诉记录", tags = "投诉记录接口")
public class ComplaintRecordController extends BladeController {

	private final IComplaintRecordService complaintRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入complaintRecord")
	public R<ComplaintRecord> detail(ComplaintRecord complaintRecord) {
		ComplaintRecord detail = complaintRecordService.getOne(Condition.getQueryWrapper(complaintRecord));
		return R.data(detail);
	}

	/**
	 * 分页 投诉记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "投诉列表", notes = "传入complaintRecord")
	public R<IPage<ComplaintRecord>> list(ComplaintRecordDTO complaintRecord, Query query) {
		QueryWrapper<ComplaintRecord> queryWrapper = Condition.getQueryWrapper(complaintRecord);
		LambdaQueryWrapper<ComplaintRecord> lambdaQueryWrapper=  queryWrapper.lambda()
			.orderByDesc(ComplaintRecord::getCreateTime)
			.between(Func.isNotEmpty(complaintRecord.getStartTime()) && Func.isNotEmpty(complaintRecord.getEndTime()), ComplaintRecord::getCreateTime, complaintRecord.getStartTime(), complaintRecord.getEndTime());
		if (complaintRecord.getBusinessType() == null || complaintRecord.getBusinessType() == 0) {
			lambdaQueryWrapper.between(ComplaintRecord::getDestType,1,2);
		} else if (complaintRecord.getBusinessType() == 1) {
			lambdaQueryWrapper.between(ComplaintRecord::getDestType,3,4);
		} else if (complaintRecord.getBusinessType() == 2) {
			lambdaQueryWrapper.between(ComplaintRecord::getDestType,5,6);
		}
		IPage<ComplaintRecord> pages = complaintRecordService.page(Condition.getPage(query), queryWrapper);
		return R.data(pages);
	}

	/**
	 * 自定义分页 投诉记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入complaintRecord")
	public R<IPage<ComplaintRecordVO>> page(ComplaintRecordVO complaintRecord, Query query) {
		IPage<ComplaintRecordVO> pages = complaintRecordService.selectComplaintRecordPage(Condition.getPage(query), complaintRecord);
		return R.data(pages);
	}

	/**
	 * 新增 投诉记录
	 */
    @ApiLog("新增 投诉记录")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入complaintRecord")
	public R save(@Valid @RequestBody ComplaintRecord complaintRecord) {
		return R.status(complaintRecordService.save(complaintRecord));
	}

	/**
	 * 修改 投诉记录
	 */
    @ApiLog("修改 投诉记录")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入complaintRecord")
	public R update(@Valid @RequestBody ComplaintRecord complaintRecord) {
		return R.status(complaintRecordService.updateById(complaintRecord));
	}

	/**
	 * 新增或修改 投诉记录
	 */
    @ApiLog("新增或修改 投诉记录")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入complaintRecord")
	public R submit(@Valid @RequestBody ComplaintRecord complaintRecord) {
		return R.status(complaintRecordService.saveOrUpdate(complaintRecord));
	}


	/**
	 * 删除 投诉记录
	 */
    @ApiLog("删除 投诉记录")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(complaintRecordService.removeByIds(Func.toLongList(ids)));
	}


}
