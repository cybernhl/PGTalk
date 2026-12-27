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
package org.springblade.im.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.core.tool.api.R;
import org.springblade.im.live.dto.LiveRoomDTO;
import org.springblade.im.live.entity.LiveRoom;
import org.springblade.im.model.dto.AgoraPlayerDTO;
import org.springblade.im.live.vo.LiveRoomVO;

import java.util.List;

/**
 * 直播间 服务类
 *
 * @author BladeX
 * @since 2021-01-19
 */
public interface ILiveRoomService extends IService<LiveRoom> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param liveRoom
	 * @return
	 */
	IPage<LiveRoomVO> selectLiveRoomPage(IPage<LiveRoomVO> page, LiveRoomVO liveRoom);

    IPage<LiveRoomVO> getRoomList(IPage<LiveRoomVO> page, LiveRoomDTO liveRoom);

	R updateLiveRoom(LiveRoom liveRoom);

    R updateUserStatus(Long userId, Integer userStatus);

    R shareScreen(AgoraPlayerDTO agoraPlayerDTO);

    R screenRecording(String anchorId);

    R stopShareScreen(Long anchorId);

	/**
	 * 關閉直播間
	 * @param liveId
	 * @return
	 */
	R stopLiveRoom(Long liveId);

	R updateDetectYellow(LiveRoom liveRoom);

    List<Long> getOpenLiveAnchorIds();
}
