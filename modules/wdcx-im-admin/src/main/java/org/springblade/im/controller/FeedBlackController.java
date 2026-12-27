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
import org.springframework.web.bind.annotation.*;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.excel.util.ExcelUtil;
import org.springblade.im.excel.FeedBlackExcelVo;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.feed.entity.FeedBlack;
import org.springblade.im.feed.vo.FeedBlackVO;
import org.springblade.im.service.IFeedBlackService;
import org.springblade.core.boot.ctrl.BladeController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 朋友圈黑名單 控制器
 *
 * @author BladeX
 * @since 2022-01-21
 */
@RestController
@AllArgsConstructor
@RequestMapping("/feedblack")
@Api(value = "朋友圈黑名單", tags = "朋友圈黑名單接口")
public class FeedBlackController extends BladeController {

	private final IFeedBlackService feedBlackService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入feedBlack")
	public R<FeedBlack> detail(FeedBlack feedBlack) {
		FeedBlack detail = feedBlackService.getOne(Condition.getQueryWrapper(feedBlack));
		return R.data(detail);
	}

	/**
	 * 分页 朋友圈黑名單
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入feedBlack")
	public R<IPage<FeedBlack>> list(FeedBlack feedBlack, Query query) {
		IPage<FeedBlack> pages = feedBlackService.page(Condition.getPage(query), Condition.getQueryWrapper(feedBlack));
		return R.data(pages);
	}

	/**
	 * 自定义分页 朋友圈黑名單
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入feedBlack")
	public R<IPage<FeedBlackVO>> page(FeedBlackVO feedBlack, Query query) {
		IPage<FeedBlackVO> pages = feedBlackService.selectFeedBlackPage(Condition.getPage(query), feedBlack);
		return R.data(pages);
	}

	/**
	 * 新增 朋友圈黑名單
	 */
    @ApiLog("新增 朋友圈黑名單")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入feedBlack")
	public R save(@Valid @RequestBody FeedBlack feedBlack) {
		return R.status(feedBlackService.save(feedBlack));
	}

	/**
	 * 修改 朋友圈黑名單
	 */
    @ApiLog("修改 朋友圈黑名單")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入feedBlack")
	public R update(@Valid @RequestBody FeedBlack feedBlack) {
		return R.status(feedBlackService.updateById(feedBlack));
	}

	/**
	 * 新增或修改 朋友圈黑名單
	 */
    @ApiLog("新增或修改 朋友圈黑名單")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入feedBlack")
	public R submit(@Valid @RequestBody FeedBlack feedBlack) {
		return R.status(feedBlackService.saveOrUpdate(feedBlack));
	}


	/**
	 * 删除 朋友圈黑名單
	 */
    @ApiLog("删除 朋友圈黑名單")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(feedBlackService.removeByIds(Func.toLongList(ids)));
	}


    /**
     * 导出 朋友圈黑名單
     */
    @GetMapping("/export")
    @ApiOperationSupport(order = 9)
    @ApiOperation(value = "导出", notes = "传入feedBlack")
    public void export(FeedBlack feedBlack, HttpServletResponse response) {
        List<FeedBlackExcelVo> list = feedBlackService.exportFeedBlack(feedBlack);
        ExcelUtil.export(response, "朋友圈黑名單" + DateUtil.time(), "朋友圈黑名單", list, FeedBlackExcelVo.class);
    }

}
