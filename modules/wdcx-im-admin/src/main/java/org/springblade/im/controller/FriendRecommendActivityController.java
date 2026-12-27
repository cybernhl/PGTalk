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
import io.swagger.annotations.*;
import com.github.xiaoymin.knife4j.annotations.ApiOperationSupport;
import lombok.AllArgsConstructor;
import javax.validation.Valid;

import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.friend.entity.FriendRecommend;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.model.dto.FriendRecommendActivityDTO;
import org.springblade.im.service.IFriendRecommendService;
import org.springblade.im.service.IUserService;
import org.springframework.web.bind.annotation.*;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.friend.entity.FriendRecommendActivity;
import org.springblade.im.friend.vo.FriendRecommendActivityVO;
import org.springblade.im.service.IFriendRecommendActivityService;
import org.springblade.core.boot.ctrl.BladeController;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 推荐好友活动 控制器
 *
 * @author BladeX
 * @since 2020-12-18
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/friendrecommendactivity")
@Api(value = "推荐好友活动", tags = "推荐好友活动接口")
public class FriendRecommendActivityController extends BladeController {

	private final IFriendRecommendActivityService friendRecommendActivityService;

	private IFriendRecommendService friendRecommendService;

	private IUserService userService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入friendRecommendActivity")
	public R<FriendRecommendActivity> detail(FriendRecommendActivity friendRecommendActivity) {
		FriendRecommendActivity detail = friendRecommendActivityService.getOne(Condition.getQueryWrapper(friendRecommendActivity));
		FriendRecommend temp = new FriendRecommend();
		temp.setActivityId(detail.getId());
		List<FriendRecommend> list = friendRecommendService.list(new QueryWrapper<>(temp));

		List<Long> userIdList = new ArrayList<>();
		for (FriendRecommend recommend: list) {
			userIdList.add(recommend.getFriendId());
		}
		List<ImUser> users = userService.listByIds(userIdList);

		List<Long> boyIdList = new ArrayList<>();
		List<Long> girlIdList = new ArrayList<>();
		for (ImUser user: users) {
			if (StringUtil.isNoneBlank(user.getSex())) {
				if(user.getSex().equals("1")) {
					boyIdList.add(user.getId());
				}
				if (user.getSex().equals("2")) {
					girlIdList.add(user.getId());
				}
			}
		}
		FriendRecommendActivityDTO friendRecommendActivityDTO = BeanUtil.copy(detail,FriendRecommendActivityDTO.class);
		friendRecommendActivityDTO.setDefaultBoy(StringUtil.join(boyIdList,","));
		friendRecommendActivityDTO.setDefaultGirl(StringUtil.join(girlIdList,","));
		return R.data(friendRecommendActivityDTO);
	}

	/**
	 * 分页 推荐好友活动
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入friendRecommendActivity")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "createTime_datege", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "createTime_datele", value = "结束时间", paramType = "query", dataType = "string")
	})
	public R<IPage<FriendRecommendActivity>> list(@RequestParam Map<String, Object> friendRecommendActivity, Query query) {
		IPage<FriendRecommendActivity> pages = friendRecommendActivityService.page(Condition.getPage(query), Condition.getQueryWrapper(friendRecommendActivity, FriendRecommendActivity.class).lambda());
		return R.data(pages);
	}

	/**
	 * 自定义分页 推荐好友活动
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入friendRecommendActivity")
	public R<IPage<FriendRecommendActivityVO>> page(FriendRecommendActivityVO friendRecommendActivity, Query query) {
		IPage<FriendRecommendActivityVO> pages = friendRecommendActivityService.selectFriendRecommendActivityPage(Condition.getPage(query), friendRecommendActivity);
		return R.data(pages);
	}

	/**
	 * 新增 推荐好友活动
	 */
    @ApiLog("新增 推荐好友活动")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入friendRecommendActivity")
	public R save(@Valid @RequestBody FriendRecommendActivity friendRecommendActivity) {
		return R.status(friendRecommendActivityService.save(friendRecommendActivity));
	}

	/**
	 * 修改 推荐好友活动
	 */
    @ApiLog("修改 推荐好友活动")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "修改", notes = "传入friendRecommendActivity")
	public R update(@Valid @RequestBody FriendRecommendActivity friendRecommendActivity) {
		return R.status(friendRecommendActivityService.updateById(friendRecommendActivity));
	}

	/**
	 * 新增或修改 推荐好友活动
	 */
    @ApiLog("新增或修改 推荐好友活动")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入friendRecommendActivity")
	public R submit(@Valid @RequestBody FriendRecommendActivityDTO friendRecommendActivity) {
		return friendRecommendActivityService.submit(friendRecommendActivity);
	}


	/**
	 * 删除 推荐好友活动
	 */
    @ApiLog("删除 推荐好友活动")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(friendRecommendActivityService.removeByIds(Func.toLongList(ids)));
	}


}
