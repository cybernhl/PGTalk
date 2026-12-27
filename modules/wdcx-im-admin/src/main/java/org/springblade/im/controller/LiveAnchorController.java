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
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.AllArgsConstructor;
import org.springblade.core.boot.ctrl.BladeController;
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.live.dto.LiveUserDTO;
import org.springblade.im.live.entity.LiveRoom;
import org.springblade.im.live.entity.LiveUser;
import org.springblade.im.service.ILiveFansService;
import org.springblade.im.service.ILiveRoomService;
import org.springblade.im.service.ILiveUserService;
import org.springblade.im.live.vo.LiveUserVO;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDateTime;

/**
 * 主播 控制器
 *
 * @author BladeX
 * @since 2021-01-19
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/liveAnchor")
@Api(value = "播主管理", tags = "播主管理接口")
public class LiveAnchorController extends BladeController {

	private final ILiveUserService liveUserService;
	private final ILiveRoomService liveRoomService;
	private final ILiveFansService liveFansService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveUser")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "userId", value = "用戶Id", paramType = "query", dataType = "string")
	})
	public R<LiveUser> detail(LiveUserDTO liveUserDTO) {
		LiveUser detail = liveUserService.getDetail(liveUserDTO);
		return R.data(detail);
	}

	/**
	 * 分页 主播
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "分页", notes = "传入liveUser")
	@ApiImplicitParams({
		@ApiImplicitParam(name = "begTime", value = "开始时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "endTime", value = "结束时间", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "userId", value = "主播Id", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "telephone", value = "联络电话", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "liveClassifyId", value = "直播类型", paramType = "query", dataType = "string"),
		@ApiImplicitParam(name = "userStatus", value = "状态", paramType = "query", dataType = "string"),
	})
	public R<IPage<LiveUserVO>> list(LiveUserDTO liveUserDTO, Query query) {
		IPage<LiveUserVO> pages = liveUserService.getAuthorList(Condition.getPage(query), liveUserDTO);
		return R.data(pages);
	}


	/**
	 * 新增或修改 直播分类
	 */
	@ApiLog("修改播主信息")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "liveUser")
	public R submit(@Valid @RequestBody LiveUser liveUser) {
		if (Func.isEmpty(liveUser.getAgentId())) {
			liveUser.setAgentId(0L);
		}
		liveRoomService.lambdaUpdate().eq(LiveRoom::getUserId, liveUser.getUserId())
			.set(LiveRoom::getUpdateTime, LocalDateTime.now())
			.set(LiveRoom::getOperator, AuthUtil.getUserName())
			.update();
		return R.status(liveUserService.updateById(liveUser));
	}

	@ApiLog("刷新粉丝缓存")
	@PostMapping("/refreshLiveFansCache")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "刷新粉丝缓存", notes = "liveUser")
	public R refreshLiveFansCache() {
		liveFansService.refreshLiveFansCache();
		return R.status(true);
	}
}
