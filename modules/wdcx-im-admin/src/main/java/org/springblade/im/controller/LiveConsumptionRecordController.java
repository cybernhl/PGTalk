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
import org.springblade.im.live.entity.LiveConsumptionRecord;
import org.springblade.im.live.vo.LiveConsumptionRecordVO;
import org.springblade.im.model.excel.LiveConsumptionRecordExcelVo;
import org.springblade.im.service.ILiveConsumptionRecordService;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 直播消费记录 控制器
 *
 * @author BladeX
 * @since 2021-01-18
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/liveconsumptionrecord")
@Api(value = "直播消费记录", tags = "直播消费记录接口")
public class LiveConsumptionRecordController extends BladeController {

	private final ILiveConsumptionRecordService liveConsumptionRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveConsumptionRecord")
	public R<LiveConsumptionRecord> detail(LiveConsumptionRecord liveConsumptionRecord) {
		LiveConsumptionRecord detail = liveConsumptionRecordService.getOne(Condition.getQueryWrapper(liveConsumptionRecord));
		return R.data(detail);
	}

	/**
	 * 分页 直播消费记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "直播消费记录", notes = "传入liveConsumptionRecord")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "currencyType_equal", value = "貨幣類型 0 PGP 1 鑽石", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "userId_equal", value = "用户Id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "anchorId_equal", value = "主播Id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "liveId_equal", value = "直播Id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "giftName_like", value = "礼物名字", paramType = "query", dataType = "string"),
	})
	public R<IPage<LiveConsumptionRecord>> list(@ApiIgnore @RequestParam Map<String, Object> liveConsumptionRecord, Query query) {
		IPage<LiveConsumptionRecord> pages = liveConsumptionRecordService.page(Condition.getPage(query),
			Condition.getQueryWrapper(liveConsumptionRecord, LiveConsumptionRecord.class).lambda().orderByDesc(LiveConsumptionRecord::getId));
		return R.data(pages);
	}

	/**
	 * 自定义分页 直播消费记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveConsumptionRecord")
	public R<IPage<LiveConsumptionRecordVO>> page(LiveConsumptionRecordVO liveConsumptionRecord, Query query) {
		IPage<LiveConsumptionRecordVO> pages = liveConsumptionRecordService.selectLiveConsumptionRecordPage(Condition.getPage(query), liveConsumptionRecord);
		return R.data(pages);
	}

	/**
	 * 新增 直播消费记录
	 */
    @ApiLog("新增 直播消费记录")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveConsumptionRecord")
	public R save(@Valid @RequestBody LiveConsumptionRecord liveConsumptionRecord) {
		return R.status(liveConsumptionRecordService.save(liveConsumptionRecord));
	}

	/**
	 * 修改 直播消费记录
	 */
    @ApiLog("修改 直播消费记录")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入liveConsumptionRecord")
	public R update(@Valid @RequestBody LiveConsumptionRecord liveConsumptionRecord) {
		return R.status(liveConsumptionRecordService.updateById(liveConsumptionRecord));
	}

	/**
	 * 新增或修改 直播消费记录
	 */
    @ApiLog("新增或修改 直播消费记录")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveConsumptionRecord")
	public R submit(@Valid @RequestBody LiveConsumptionRecord liveConsumptionRecord) {
		return R.status(liveConsumptionRecordService.saveOrUpdate(liveConsumptionRecord));
	}


	/**
	 * 删除 直播消费记录
	 */
    @ApiLog("删除 直播消费记录")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveConsumptionRecordService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/export")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "导出禮物打賞記錄", notes = "传入liveConsumptionRecord")
	public void export(@ApiIgnore @RequestParam Map<String, Object> liveConsumptionRecord, HttpServletResponse response) {
		List<LiveConsumptionRecordExcelVo> list = liveConsumptionRecordService.exportLiveConsumptionRecord(liveConsumptionRecord);
		ExcelUtil.export(response, "禮物打賞記錄" + DateUtil.time(), "禮物打賞記錄", list, LiveConsumptionRecordExcelVo.class);
	}

}
