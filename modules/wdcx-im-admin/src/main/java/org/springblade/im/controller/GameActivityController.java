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
import org.springblade.im.activity.entity.GameActivity;
import org.springblade.im.activity.vo.GameActivityVO;
import org.springblade.im.excel.GameActivityExcelVo;
import org.springblade.im.service.IGameActivityService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * 遊戲活动 控制器
 *
 * @author BladeX
 * @since 2022-11-02
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/gameactivity")
@Api(value = "遊戲活动", tags = "遊戲活动接口")
public class GameActivityController extends BladeController {

	private final IGameActivityService gameActivityService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入gameActivity")
	public R<GameActivity> detail(GameActivity gameActivity) {
		GameActivity detail = gameActivityService.getOne(Condition.getQueryWrapper(gameActivity));
		return R.data(detail);
	}

	/**
	 * 分页 遊戲活动
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "遊戲活动", notes = "传入gameActivity")
	public R<IPage<GameActivity>> list(@RequestParam Map<String, Object> gameActivity, Query query) {
		IPage<GameActivity> pages = gameActivityService.page(Condition.getPage(query), Condition.getQueryWrapper(gameActivity, GameActivity.class).lambda().orderByAsc(GameActivity::getSort));
		return R.data(pages);
	}

	/**
	 * 自定义分页 遊戲活动
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入gameActivity")
	public R<IPage<GameActivityVO>> page(GameActivityVO gameActivity, Query query) {
		IPage<GameActivityVO> pages = gameActivityService.selectGameActivityPage(Condition.getPage(query), gameActivity);
		return R.data(pages);
	}

	/**
	 * 新增 遊戲活动
	 */
	@CacheEvict(cacheNames = "GameActivityListCache", key = "'enable'")
    @ApiLog("新增 遊戲活动")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入gameActivity")
	public R save(@Valid @RequestBody GameActivity gameActivity) {
		return R.status(gameActivityService.save(gameActivity));
	}

	/**
	 * 修改 遊戲活动
	 */
	@Caching(evict = {
		@CacheEvict(cacheNames = "GameActivityListCache", key = "'enable'"),
		@CacheEvict(cacheNames = "GameActivityCache", key = "#gameActivity.id")
	})
    @ApiLog("修改 遊戲活动")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入gameActivity")
	public R update(@Valid @RequestBody GameActivity gameActivity) {
		return R.status(gameActivityService.updateById(gameActivity));
	}

	/**
	 * 新增或修改 遊戲活动
	 */
	@Caching(evict = {
		@CacheEvict(cacheNames = "GameActivityListCache", key = "'enable'"),
		@CacheEvict(cacheNames = "GameActivityCache", key = "#gameActivity.id", condition = "#gameActivity.id != null")
	})
    @ApiLog("新增或修改 遊戲活动")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入gameActivity")
	public R submit(@Valid @RequestBody GameActivity gameActivity) {
		return R.status(gameActivityService.saveOrUpdate(gameActivity));
	}


	/**
	 * 删除 遊戲活动
	 */
    @ApiLog("删除 遊戲活动")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(gameActivityService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 遊戲活动
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入gameActivity")
    public void export(GameActivity gameActivity, HttpServletResponse response) {
        List<GameActivityExcelVo> list = gameActivityService.exportGameActivity(gameActivity);
        ExcelUtil.export(response, "遊戲活动" + DateUtil.time(), "遊戲活动", list, GameActivityExcelVo.class);
    }

}
