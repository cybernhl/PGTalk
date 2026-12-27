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
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.feed.entity.FeedPraise;
import org.springblade.im.feed.vo.FeedPraiseVO;
import org.springblade.im.service.IFeedPraiseService;
import org.springblade.core.boot.ctrl.BladeController;

/**
 * 朋友圈点赞 控制器
 *
 * @author BladeX
 * @since 2020-07-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/feedpraise")
@Api(value = "朋友圈点赞", tags = "朋友圈点赞接口")
public class FeedPraiseController extends BladeController {

	private final IFeedPraiseService feedPraiseService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入feedPraise")
	public R<FeedPraise> detail(FeedPraise feedPraise) {
		FeedPraise detail = feedPraiseService.getOne(Condition.getQueryWrapper(feedPraise));
		return R.data(detail);
	}

	/**
	 * 分页 朋友圈点赞
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入feedPraise")
	public R<IPage<FeedPraise>> list(FeedPraise feedPraise, Query query) {
		IPage<FeedPraise> pages = feedPraiseService.page(Condition.getPage(query), Condition.getQueryWrapper(feedPraise));
		return R.data(pages);
	}

	/**
	 * 自定义分页 朋友圈点赞
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入feedPraise")
	public R<IPage<FeedPraiseVO>> page(FeedPraiseVO feedPraise, Query query) {
		IPage<FeedPraiseVO> pages = feedPraiseService.selectFeedPraisePage(Condition.getPage(query), feedPraise);
		return R.data(pages);
	}

	/**
	 * 新增 朋友圈点赞
	 */
    @ApiLog("新增 朋友圈点赞")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入feedPraise")
	public R save(@Valid @RequestBody FeedPraise feedPraise) {
		return R.status(feedPraiseService.save(feedPraise));
	}

	/**
	 * 修改 朋友圈点赞
	 */
    @ApiLog("修改 朋友圈点赞")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入feedPraise")
	public R update(@Valid @RequestBody FeedPraise feedPraise) {
		return R.status(feedPraiseService.updateById(feedPraise));
	}

	/**
	 * 新增或修改 朋友圈点赞
	 */
    @ApiLog("新增或修改 朋友圈点赞")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入feedPraise")
	public R submit(@Valid @RequestBody FeedPraise feedPraise) {
		return R.status(feedPraiseService.saveOrUpdate(feedPraise));
	}


	/**
	 * 删除 朋友圈点赞
	 */
    @ApiLog("删除 朋友圈点赞")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(feedPraiseService.removeByIds(Func.toLongList(ids)));
	}


}
