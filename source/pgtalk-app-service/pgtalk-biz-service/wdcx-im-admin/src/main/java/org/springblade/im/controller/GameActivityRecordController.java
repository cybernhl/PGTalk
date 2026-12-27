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
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.GameActivityRecord;
import org.springblade.im.activity.vo.GameActivityRecordVO;
import org.springblade.im.excel.GameActivityRecordExcelVo;
import org.springblade.im.service.IGameActivityRecordService;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 遊戲活动抽奖记录 控制器
 *
 * @author BladeX
 * @since 2022-11-01
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/gameactivityrecord")
@Api(value = "遊戲活动抽奖记录", tags = "遊戲活动抽奖记录接口")
public class GameActivityRecordController extends BladeController {

	private final IGameActivityRecordService gameActivityRecordService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入gameActivityRecord")
	public R<GameActivityRecord> detail(GameActivityRecord gameActivityRecord) {
		GameActivityRecord detail = gameActivityRecordService.getOne(Condition.getQueryWrapper(gameActivityRecord));
		return R.data(detail);
	}

	/**
	 * 分页 遊戲活动抽奖记录
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "遊戲活动抽奖记录", notes = "传入gameActivityRecord")
	public R<IPage<GameActivityRecord>> list(@RequestParam Map<String, Object> gameActivityRecord, Query query) {
		IPage<GameActivityRecord> pages = gameActivityRecordService.page(Condition.getPage(query), Condition.getQueryWrapper(gameActivityRecord, GameActivityRecord.class).lambda().orderByDesc(GameActivityRecord::getCreateTime));
		return R.data(pages);
	}

	/**
	 * 自定义分页 遊戲活动抽奖记录
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入gameActivityRecord")
	public R<IPage<GameActivityRecordVO>> page(GameActivityRecordVO gameActivityRecord, Query query) {
		IPage<GameActivityRecordVO> pages = gameActivityRecordService.selectGameActivityRecordPage(Condition.getPage(query), gameActivityRecord);
		return R.data(pages);
	}

	/**
	 * 新增 遊戲活动抽奖记录
	 */
    @ApiLog("新增 遊戲活动抽奖记录")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入gameActivityRecord")
	public R save(@Valid @RequestBody GameActivityRecord gameActivityRecord) {
		return R.status(gameActivityRecordService.save(gameActivityRecord));
	}

	/**
	 * 修改 遊戲活动抽奖记录
	 */
    @ApiLog("修改 遊戲活动抽奖记录")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入gameActivityRecord")
	public R update(@Valid @RequestBody GameActivityRecord gameActivityRecord) {
		return R.status(gameActivityRecordService.updateById(gameActivityRecord));
	}

	/**
	 * 新增或修改 遊戲活动抽奖记录
	 */
    @ApiLog("新增或修改 遊戲活动抽奖记录")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入gameActivityRecord")
	public R submit(@Valid @RequestBody GameActivityRecord gameActivityRecord) {
		return R.status(gameActivityRecordService.saveOrUpdate(gameActivityRecord));
	}


	/**
	 * 删除 遊戲活动抽奖记录
	 */
    @ApiLog("删除 遊戲活动抽奖记录")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(gameActivityRecordService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 遊戲活动抽奖记录
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入gameActivityRecord")
    public void export(@RequestParam Map<String, Object>  gameActivityRecord, HttpServletResponse response) {
        List<GameActivityRecordExcelVo> list = gameActivityRecordService.exportGameActivityRecord(gameActivityRecord);
        ExcelUtil.export(response, "遊戲活动抽奖记录" + DateUtil.time(), "遊戲活动抽奖记录", list, GameActivityRecordExcelVo.class);
    }

}
