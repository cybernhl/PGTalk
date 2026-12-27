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
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.feed.entity.Feed;
import org.springblade.im.service.IFeedService;
import org.springblade.im.feed.vo.FeedVO;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import javax.validation.Valid;
import java.util.Map;

/**
 * 朋友圈 控制器
 *
 * @author BladeX
 * @since 2020-07-09
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/feed")
@Api(value = "朋友圈", tags = "朋友圈接口")
public class FeedController extends BladeController {

	private final IFeedService feedService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入feed")
	public R<Feed> detail(Feed feed) {
		Feed detail = feedService.getOne(Condition.getQueryWrapper(feed));
		return R.data(detail);
	}

	/**
	 * 分页 朋友圈
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "朋友圈列表", notes = "传入feed")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_ge", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_le", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "userId_equal", value = "用户id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "feedText", value = "内容", paramType = "query", dataType = "string"),
	})
	public R<IPage<Feed>> list(@ApiIgnore @RequestParam Map<String, Object> feed, Query query) {
		IPage<Feed> pages = feedService.page(Condition.getPage(query), Condition.getQueryWrapper(feed, Feed.class).lambda().orderByDesc(Feed::getCreateTime));
		return R.data(pages);
	}


	/**
	 * 新增 朋友圈
	 */
    @ApiLog("新增 朋友圈")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入feed")
	public R save(@Valid @RequestBody Feed feed) {
    	feed.setOperator(AuthUtil.getUserName());
    	feed.setCreateTime(System.currentTimeMillis());
    	feed.setUpdateTime(System.currentTimeMillis());
		return R.status(feedService.save(feed));
	}

	/**
	 * 修改 朋友圈
	 */
    @ApiLog("修改 朋友圈")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入feed")
	public R update(@Valid @RequestBody Feed feed) {
		feed.setOperator(AuthUtil.getUserName());
		feed.setUpdateTime(System.currentTimeMillis());
		return R.status(feedService.updateById(feed));
	}

	/**
	 * 新增或修改 朋友圈
	 */
    @ApiLog("新增或修改 朋友圈")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入feed")
	public R submit(@Valid @RequestBody Feed feed) {
		if (Func.isNull(feed.getId())) {
			feed.setCreateTime(System.currentTimeMillis());
		}
		feed.setOperator(AuthUtil.getUserName());
		feed.setUpdateTime(System.currentTimeMillis());
		return R.status(feedService.saveOrUpdate(feed));
	}


	/**
	 * 删除 朋友圈
	 */
    @ApiLog("删除 朋友圈")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(feedService.removeFeed(ids));
	}

	/**
	 *  首頁life模塊
	 */
	@GetMapping("/getIndexLife")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "分页", notes = "传入feed")
	public R<IPage<FeedVO>> page(FeedVO feed, Query query) {
		IPage<FeedVO> pages = feedService.selectFeedPage(Condition.getPage(query), feed);
		return R.data(pages);
	}
}
