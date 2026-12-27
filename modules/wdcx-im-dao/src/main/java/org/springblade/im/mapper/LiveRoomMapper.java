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
package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.live.entity.LiveRoom;
import org.springblade.im.live.vo.LiveRoomVO;

import java.util.List;
import java.util.Map;

/**
 * 直播间 Mapper 接口
 *
 * @author BladeX
 * @since 2021-01-19
 */
public interface LiveRoomMapper extends BaseMapper<LiveRoom> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param liveRoom
	 * @return
	 */
	List<LiveRoomVO> selectLiveRoomPage(IPage page, LiveRoomVO liveRoom);

	/**
	 * 直播列表
	 * @param page
	 * @param wrapper
	 * @return
	 */
	List<LiveRoomVO> getRoomList(@Param("page") IPage page, @Param(Constants.WRAPPER) Wrapper<LiveRoom> wrapper);

	List<Map<String, Object>> selectRoomList(
		IPage<Map<String, Object>> page,
		@Param("liveClassifyId") Long liveClassifyId,
		@Param("livingUserIdList") List<String> livingUserIdList,
		@Param("anchorId") Long anchorId,
		@Param("liveStatus") Integer liveStatus);

	List<Map<String, Object>> selectOpenRoomList(
		@Param("liveClassifyId") Long liveClassifyId,
		@Param("livingUserIdList") List<String> livingUserIdList,
		@Param("anchorId") Long anchorId,
		@Param("liveStatus") Integer liveStatus);

	List<Map<String, Object>> selectSubscribeRoomList(@Param("userId") Long userId,@Param("liveStatus") Integer liveStatus,@Param("anchorId") Long anchorId);

	Integer selectInProgressNum(@Param("userId") Long userId);

	List<Map<String,Object>> selectLiveRoomList(@Param("page") IPage page, @Param(Constants.WRAPPER) Wrapper<LiveRoom> wrapper);

}
