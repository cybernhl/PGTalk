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
import org.springblade.im.activity.entity.GameActivityPrize;
import org.springblade.im.activity.vo.GameActivityPrizeVO;
import org.springblade.im.excel.GameActivityPrizeExcelVo;
import org.springblade.im.service.IGameActivityPrizeService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;

/**
 * 遊戲活动奖品 控制器
 *
 * @author BladeX
 * @since 2022-11-01
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/gameactivityprize")
@Api(value = "遊戲活动奖品", tags = "遊戲活动奖品接口")
public class GameActivityPrizeController extends BladeController {

	private final IGameActivityPrizeService gameActivityPrizeService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入gameActivityPrize")
	public R<GameActivityPrize> detail(GameActivityPrize gameActivityPrize) {
		GameActivityPrize detail = gameActivityPrizeService.getOne(Condition.getQueryWrapper(gameActivityPrize));
		return R.data(detail);
	}

	/**
	 * 分页 遊戲活动奖品
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入gameActivityPrize")
	public R<IPage<GameActivityPrize>> list(GameActivityPrize gameActivityPrize, Query query) {
		IPage<GameActivityPrize> pages = gameActivityPrizeService.page(Condition.getPage(query), Condition.getQueryWrapper(gameActivityPrize));
		return R.data(pages);
	}

	/**
	 * 自定义分页 遊戲活动奖品
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入gameActivityPrize")
	public R<IPage<GameActivityPrizeVO>> page(GameActivityPrizeVO gameActivityPrize, Query query) {
		IPage<GameActivityPrizeVO> pages = gameActivityPrizeService.selectGameActivityPrizePage(Condition.getPage(query), gameActivityPrize);
		return R.data(pages);
	}

	/**
	 * 新增 遊戲活动奖品
	 */
    @ApiLog("新增 遊戲活动奖品")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入gameActivityPrize")
	public R save(@Valid @RequestBody GameActivityPrize gameActivityPrize) {
		return R.status(gameActivityPrizeService.save(gameActivityPrize));
	}

	/**
	 * 修改 遊戲活动奖品
	 */
    @ApiLog("修改 遊戲活动奖品")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入gameActivityPrize")
	public R update(@Valid @RequestBody GameActivityPrize gameActivityPrize) {
		return R.status(gameActivityPrizeService.updateById(gameActivityPrize));
	}

	/**
	 * 新增或修改 遊戲活动奖品
	 */
	@CacheEvict(cacheNames = "GameActivityPrizeCache", key = "#gameActivityPrize.id")
	@ApiLog("新增或修改 遊戲活动奖品")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入gameActivityPrize")
	public R submit(@Valid @RequestBody GameActivityPrize gameActivityPrize) {
		return R.status(gameActivityPrizeService.saveOrUpdate(gameActivityPrize));
	}


	/**
	 * 删除 遊戲活动奖品
	 */
    @ApiLog("删除 遊戲活动奖品")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(gameActivityPrizeService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 遊戲活动奖品
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入gameActivityPrize")
    public void export(GameActivityPrize gameActivityPrize, HttpServletResponse response) {
        List<GameActivityPrizeExcelVo> list = gameActivityPrizeService.exportGameActivityPrize(gameActivityPrize);
        ExcelUtil.export(response, "遊戲活动奖品" + DateUtil.time(), "遊戲活动奖品", list, GameActivityPrizeExcelVo.class);
    }

}
