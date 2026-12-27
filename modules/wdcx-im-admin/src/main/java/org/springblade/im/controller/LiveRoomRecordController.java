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
import org.springblade.common.model.MongoPage;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.live.entity.LiveRoomRecord;
import org.springblade.im.live.vo.LiveRoomRecordVO;
import org.springblade.im.live.dto.LiveMessageSearchDTO;
import org.springblade.im.model.excel.LiveMessageExcelVo;
import org.springblade.im.model.excel.LiveRoomRecordExcelVo;
import org.springblade.im.service.ILiveRoomRecordService;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 直播记录 控制器
 *
 * @author BladeX
 * @since 2021-01-22
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/liveroomrecord")
@Api(value = "直播记录", tags = "直播记录接口")
public class LiveRoomRecordController extends BladeController {

	private final ILiveRoomRecordService liveRoomRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveRoomRecord")
	public R<LiveRoomRecord> detail(LiveRoomRecord liveRoomRecord) {
		LiveRoomRecord detail = liveRoomRecordService.getOne(Condition.getQueryWrapper(liveRoomRecord));
		return R.data(detail);
	}

	/**
	 * 分页 直播记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入liveRoomRecord")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "userId_equal", value = "用户Id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "liveClassifyId_equal", value = "直播类型", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "roomType_equal", value = "房间类型", paramType = "query", dataType = "string"),
	})
	public R<IPage<LiveRoomRecord>> list(@ApiIgnore @RequestParam Map<String, Object> liveRoomRecord,Query query) {
		IPage<LiveRoomRecord> pages = liveRoomRecordService.page(Condition.getPage(query),
			Condition.getQueryWrapper(liveRoomRecord, LiveRoomRecord.class).lambda().orderByDesc(LiveRoomRecord::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveRoomRecord")
	public R<IPage<LiveRoomRecordVO>> page(@ApiIgnore @RequestParam Map<String, Object> liveRoomRecord, Query query) {
		IPage<LiveRoomRecordVO> pages = liveRoomRecordService.selectLiveRoomRecordPage(Condition.getPage(query), liveRoomRecord);
		return R.data(pages);
	}

	/**
	 * 新增 直播记录
	 */
    @ApiLog("新增 直播记录")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveRoomRecord")
	public R save(@Valid @RequestBody LiveRoomRecord liveRoomRecord) {
		return R.status(liveRoomRecordService.save(liveRoomRecord));
	}

	/**
	 * 修改 直播记录
	 */
    @ApiLog("修改 直播记录")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveRoomRecord")
	public R update(@Valid @RequestBody LiveRoomRecord liveRoomRecord) {
		return R.status(liveRoomRecordService.updateById(liveRoomRecord));
	}

	/**
	 * 新增或修改 直播记录
	 */
    @ApiLog("新增或修改 直播记录")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveRoomRecord")
	public R submit(@Valid @RequestBody LiveRoomRecord liveRoomRecord) {
		return R.status(liveRoomRecordService.saveOrUpdate(liveRoomRecord));
	}

	@GetMapping("/export")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "导出直播記錄", notes = "传入liveRoomRecord")
	public void export(@ApiIgnore @RequestParam Map<String, Object> liveRoomRecord, HttpServletResponse response) {
		List<LiveRoomRecordExcelVo> list = liveRoomRecordService.exportLiveRoomRecord(liveRoomRecord);
		ExcelUtil.export(response, "直播記錄" + DateUtil.time(), "直播記錄", list, LiveRoomRecordExcelVo.class);
	}


	/**
	 * 删除 直播记录
	 */
    @ApiLog("删除 直播记录")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveRoomRecordService.removeByIds(Func.toLongList(ids)));
	}

	@PostMapping("/getLiveMessage")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "獲取聊天記錄")
	public R<MongoPage> getMessage(@RequestBody LiveMessageSearchDTO dto) {
		return liveRoomRecordService.getLiveMessage(dto);
	}

	@GetMapping("/exportLiveMessage")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "导出直播聊天記錄", notes = "传入liveRoomRecord")
	public void export(LiveMessageSearchDTO dto, HttpServletResponse response) {
		List<LiveMessageExcelVo> list = liveRoomRecordService.exportLiveMessage(dto);
		ExcelUtil.export(response, "直播聊天記錄" + DateUtil.time(), "直播聊天記錄", list, LiveMessageExcelVo.class);
	}

	@GetMapping("/countValidDuration")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "統計有效時長", notes = "传入liveRoomRecord")
	public R countValidDuration(@ApiIgnore @RequestParam Map<String, Object> liveRoomRecord) {
		return R.data(liveRoomRecordService.countValidDuration(liveRoomRecord));
	}
}
