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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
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
import org.springblade.im.activity.entity.UserPrizeExchangeRecord;
import org.springblade.im.excel.UserPrizeExchangeRecordExcelVo;
import org.springblade.im.service.IUserPrizeExchangeRecordService;
import org.springblade.im.activity.vo.UserPrizeExchangeRecordVO;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 用户奖品兌換记录 控制器
 *
 * @author BladeX
 * @since 2020-05-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/userprizeexchangerecord")
@Api(value = "用户奖品兌換记录", tags = "用户奖品兌換记录接口")
public class UserPrizeExchangeRecordController extends BladeController {

	private IUserPrizeExchangeRecordService userPrizeExchangeRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入userPrizeExchangeRecord")
	public R<UserPrizeExchangeRecord> detail(UserPrizeExchangeRecord userPrizeExchangeRecord) {
		UserPrizeExchangeRecord detail = userPrizeExchangeRecordService.getOne(Condition.getQueryWrapper(userPrizeExchangeRecord));
		return R.data(detail);
	}

	/**
	 * 分页 用户奖品兌換记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "獎品兌換管理列表", notes = "传入userPrizeExchangeRecord")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "userId_equal", value = "用户id", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "prizeId_equal", value = "獎品編號", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "prizeName_like", value = "獎品名稱", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "contactPerson_like", value = "聯係人", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "contactNumber_like", value = "聯係電話", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status", value = "狀態", paramType = "query", dataType = "int"),
		@ApiImplicitParam(name = "createTime_datege", value = "開始時間", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "結束時間", paramType = "query", dataType = "string"),
	})
	public R<IPage<UserPrizeExchangeRecord>> list(@RequestParam Map<String, Object> userPrizeExchangeRecord, Query query) {
		QueryWrapper<UserPrizeExchangeRecord> queryWrapper = Condition.getQueryWrapper(userPrizeExchangeRecord, UserPrizeExchangeRecord.class);
		queryWrapper.lambda().orderByDesc(UserPrizeExchangeRecord::getCreateTime);
		IPage<UserPrizeExchangeRecord> pages = userPrizeExchangeRecordService.page(Condition.getPage(query), queryWrapper);
		return R.data(pages);
	}

	/**
	 * 自定义分页 用户奖品兌換记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入userPrizeExchangeRecord")
	public R<IPage<UserPrizeExchangeRecordVO>> page(UserPrizeExchangeRecordVO userPrizeExchangeRecord, Query query) {
		IPage<UserPrizeExchangeRecordVO> pages = userPrizeExchangeRecordService.selectUserPrizeExchangeRecordPage(Condition.getPage(query), userPrizeExchangeRecord);
		return R.data(pages);
	}

	/**
	 * 新增 用户奖品兌換记录
	 */
	@ApiLog("新增 用户奖品兌換")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入userPrizeExchangeRecord")
	public R save(@Valid @RequestBody UserPrizeExchangeRecord userPrizeExchangeRecord) {
		return R.status(userPrizeExchangeRecordService.save(userPrizeExchangeRecord));
	}

	/**
	 * 修改 用户奖品兌換记录
	 */
	@ApiLog("修改 用户奖品兌換")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入userPrizeExchangeRecord")
	public R update(@Valid @RequestBody UserPrizeExchangeRecord userPrizeExchangeRecord) {
		return R.status(userPrizeExchangeRecordService.updateById(userPrizeExchangeRecord));
	}

	/**
	 * 新增或修改 用户奖品兌換记录
	 */
	@ApiLog("立刻處理用户奖品兌換")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "立刻處理", notes = "传入userPrizeExchangeRecord")
	public R submit(@Valid @RequestBody UserPrizeExchangeRecord userPrizeExchangeRecord) {
		return userPrizeExchangeRecordService.auditExchange(userPrizeExchangeRecord);
	}


	/**
	 * 删除 用户奖品兌換记录
	 */
	@ApiLog("删除 用户奖品兌換")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(userPrizeExchangeRecordService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/export")
	@ApiOperationSupport(order =9)
	@ApiImplicitParams({
		@ApiImplicitParam(name = "userId", value = "用户id", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "prizeId", value = "獎品編號", paramType = "query", dataType = "long"),
		@ApiImplicitParam(name = "prizeName_like", value = "獎品名稱", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "contactPerson_like", value = "聯係人", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "contactNumber_like", value = "聯係電話", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "status", value = "狀態", paramType = "query", dataType = "int"),
		@ApiImplicitParam(name = "createTime_datege", value = "開始時間", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "結束時間", paramType = "query", dataType = "string"),
	})
	@ApiOperation(value = "导出用戶兌獎記錄列表", notes = "传入userPrizeExchangeRecord")
	public void export(@RequestParam Map<String, Object> userPrizeExchangeRecord, HttpServletResponse response){
		QueryWrapper<UserPrizeExchangeRecord> queryWrapper = Condition.getQueryWrapper(userPrizeExchangeRecord, UserPrizeExchangeRecord.class);
		queryWrapper.lambda().orderByDesc(UserPrizeExchangeRecord::getCreateTime);
		List<UserPrizeExchangeRecordExcelVo> list = userPrizeExchangeRecordService.exportUserPrizeExchangeRecord(queryWrapper);
		ExcelUtil.export(response, "用戶兌獎記錄" + DateUtil.time(), "用戶兌獎記錄", list, UserPrizeExchangeRecordExcelVo.class);
	}

	@GetMapping("/exchangeNotice")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "兑换通知")
	public R exchangeNotice() {
		List<UserPrizeExchangeRecord> list = userPrizeExchangeRecordService.getUserPrizeExchangeRecordList(0);
		int size = list.size();
		return R.data(size);
	}
}
