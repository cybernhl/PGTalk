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
import org.springblade.core.log.annotation.ApiLog;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.mp.support.Query;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.live.dto.LiveRoomDTO;
import org.springblade.im.live.entity.LiveRoom;
import org.springblade.im.model.dto.AgoraPlayerDTO;
import org.springblade.im.service.ILiveRoomService;
import org.springblade.im.live.vo.LiveRoomVO;
import org.springblade.im.wrapper.LiveRoomWrapper;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 直播间 控制器
 *
 * @author BladeX
 * @since 2021-01-19
 */
@RestController
@AllArgsConstructor
@RequestMapping("/imAdmin/liveroom")
@Api(value = "直播间", tags = "直播间接口")
public class LiveRoomController extends BladeController {

	private final ILiveRoomService liveRoomService;

	/**
	 * 详情
	 */
	@GetMapping("/detail")
	@ApiOperationSupport(order = 1)
	@ApiOperation(value = "详情", notes = "传入liveRoom")
	public R<LiveRoom> detail(LiveRoom liveRoom) {
		LiveRoom detail = liveRoomService.getOne(Condition.getQueryWrapper(liveRoom));
		return R.data(detail);
	}

	/**
	 * 分页 直播间
	 */
	@GetMapping("/list")
	@ApiOperationSupport(order = 2)
	@ApiOperation(value = "直播监控列表", notes = "传入liveRoom")
	public R<IPage<LiveRoomVO>> list(LiveRoom liveRoom, Query query) {
		liveRoom.setLiveStatus(1);
		IPage<LiveRoom> pages = liveRoomService.page(Condition.getPage(query), Condition.getQueryWrapper(liveRoom).select("id", "(select name from im_user where id = user_id) AS user_name", "user_id", "user_status", "room_status", "live_status", "total_viewer", "live_classify_id", "room_type", "create_time", "bg_img", "title", "update_time", "operator", "pay_money", "room_pwd", "room_salt", "rule_id", "buy_url", "good_img"));
		return R.data(LiveRoomWrapper.build().pageVO(pages));
	}

	/**
	 * 自定义分页 直播间
	 */
	@GetMapping("/page")
	@ApiOperationSupport(order = 3)
	@ApiOperation(value = "分页", notes = "传入liveRoom")
	public R<IPage<LiveRoomVO>> page(LiveRoomVO liveRoom, Query query) {
		IPage<LiveRoomVO> pages = liveRoomService.selectLiveRoomPage(Condition.getPage(query), liveRoom);
		return R.data(pages);
	}

	/**
	 * 新增 直播间
	 */
    @ApiLog("新增 直播间")
	@PostMapping("/save")
	@ApiOperationSupport(order = 4)
	@ApiOperation(value = "新增", notes = "传入liveRoom")
	public R save(@Valid @RequestBody LiveRoom liveRoom) {
		return R.status(liveRoomService.save(liveRoom));
	}

	/**
	 * 修改 直播间
	 */
	@ApiLog("开/禁播")
	@PostMapping("/update")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "开/禁播", notes = "传入liveRoom")
	public R update(@Valid @RequestBody LiveRoom liveRoom) {
		return liveRoomService.updateLiveRoom(liveRoom);
	}

	/**
	 * 新增或修改 直播间
	 */
    @ApiLog("新增或修改 直播间")
	@PostMapping("/submit")
	@ApiOperationSupport(order = 6)
	@ApiOperation(value = "新增或修改", notes = "传入liveRoom")
	public R submit(@Valid @RequestBody LiveRoom liveRoom) {
		return R.status(liveRoomService.saveOrUpdate(liveRoom));
	}


	/**
	 * 删除 直播间
	 */
    @ApiLog("删除 直播间")
	@PostMapping("/remove")
	@ApiOperationSupport(order = 8)
	@ApiOperation(value = "删除", notes = "传入ids")
	public R remove(@ApiParam(value = "主键集合", required = true) @RequestParam String ids) {
		return R.status(liveRoomService.removeByIds(Func.toLongList(ids)));
	}

	@GetMapping("/roomList")
	@ApiOperationSupport(order = 9)
	@ApiOperation(value = "直播列表", notes = "传入liveRoom")
	public R<IPage<LiveRoomVO>> getRoomList(LiveRoomDTO liveRoom, Query query) {
		IPage<LiveRoomVO> pages = liveRoomService.getRoomList(Condition.getPage(query), liveRoom);
		return R.data(pages);
	}

	@ApiLog("直播投屏")
	@PostMapping("/shareScreen")
	@ApiOperationSupport(order = 10)
	@ApiOperation(value = "直播投屏", notes = "传入agoraPlayerDTO")
	public R shareScreen(@Valid @RequestBody AgoraPlayerDTO agoraPlayerDTO) {
		return liveRoomService.shareScreen(agoraPlayerDTO);
	}

	@ApiLog("直播投屏停止")
	@GetMapping("/stopShareScreen")
	@ApiOperationSupport(order = 11)
	@ApiOperation(value = "直播投屏停止", notes = "传入主播id")
	public R stopShareScreen(@RequestParam Long anchorId) {
		return liveRoomService.stopShareScreen(anchorId);
	}

	@ApiLog("直播投屏錄像")
	@GetMapping("/screenRecording")
	@ApiOperationSupport(order = 12)
	@ApiOperation(value = "直播投屏錄像", notes = "传入主播id")
	public R screenRecording(@RequestParam Long anchorId) {
		return liveRoomService.screenRecording(anchorId.toString());
	}

	@ApiLog("關閉直播間")
	@PostMapping("/stopLiveRoom")
	@ApiOperationSupport(order = 13)
	@ApiOperation(value = "關閉直播間", notes = "传入直播間id")
	public R stopLiveRoom(@RequestParam Long liveId){
    	return liveRoomService.stopLiveRoom(liveId);
	}

	/**
	 * 開/關鑒黃
	 */
	@ApiLog("開/關鑒黃")
	@PostMapping("/updateDetectYellow")
	@ApiOperationSupport(order = 5)
	@ApiOperation(value = "開/關鑒黃", notes = "传入liveRoom")
	public R updateDetectYellow(@Valid @RequestBody LiveRoom liveRoom) {
		return liveRoomService.updateDetectYellow(liveRoom);
	}
}
