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
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.third.entity.GameRechargeRecord;
import org.springblade.im.service.IGameRechargeRecordService;
import org.springblade.im.third.vo.GameRechargeRecordVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

/**
 * 第三方充值记录 控制器
 *
 * @author BladeX
 * @since 2021-04-14
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/gamerechargerecord")
@Api(value = "第三方充值记录", tags = "第三方充值记录接口")
public class GameRechargeRecordController extends BladeController {

	private final IGameRechargeRecordService gameRechargeRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入gameRechargeRecord")
	public R<GameRechargeRecord> detail(GameRechargeRecord gameRechargeRecord) {
		GameRechargeRecord detail = gameRechargeRecordService.getOne(Condition.getQueryWrapper(gameRechargeRecord));
		return R.data(detail);
	}

	/**
	 * 分页 第三方充值记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "第三方充值列表", notes = "传入gameRechargeRecord")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string")
	})
	public R<IPage<GameRechargeRecord>> list(@RequestParam Map<String, Object> gameRechargeRecord, Query query) {
		IPage<GameRechargeRecord> pages = gameRechargeRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(gameRechargeRecord, GameRechargeRecord.class).lambda().orderByDesc(GameRechargeRecord::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 第三方充值记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入gameRechargeRecord")
	public R<IPage<GameRechargeRecordVO>> page(GameRechargeRecordVO gameRechargeRecord, Query query) {
		IPage<GameRechargeRecordVO> pages = gameRechargeRecordService.selectGameRechargeRecordPage(Condition.getPage(query), gameRechargeRecord);
		return R.data(pages);
	}

	/**
	 * 新增 第三方充值记录
	 */
    @ApiLog("新增 第三方充值记录")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入gameRechargeRecord")
	public R save(@Valid @RequestBody GameRechargeRecord gameRechargeRecord) {
		return R.status(gameRechargeRecordService.save(gameRechargeRecord));
	}

	/**
	 * 修改 第三方充值记录
	 */
    @ApiLog("修改 第三方充值记录")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入gameRechargeRecord")
	public R update(@Valid @RequestBody GameRechargeRecord gameRechargeRecord) {
		return R.status(gameRechargeRecordService.updateById(gameRechargeRecord));
	}

	/**
	 * 新增或修改 第三方充值记录
	 */
    @ApiLog("新增或修改 第三方充值记录")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入gameRechargeRecord")
	public R submit(@Valid @RequestBody GameRechargeRecord gameRechargeRecord) {
		return R.status(gameRechargeRecordService.saveOrUpdate(gameRechargeRecord));
	}


	/**
	 * 删除 第三方充值记录
	 */
    @ApiLog("删除 第三方充值记录")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(gameRechargeRecordService.removeByIds(Func.toLongList(ids)));
	}


}
