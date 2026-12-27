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
import org.springblade.im.live.entity.LiveRoomRecord;
import org.springblade.im.live.vo.LiveCustomizeContentVO;
import org.springblade.im.live.vo.LivePlaybackRecordVO;
import org.springblade.im.live.vo.LiveRoomRecordVO;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 直播记录 Mapper 接口
 *
 * @author BladeX
 * @since 2021-01-22
 */
public interface LiveRoomRecordMapper extends BaseMapper<LiveRoomRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param wrapper
	 * @return
	 */
	List<LiveRoomRecordVO> selectLiveRoomRecordPage(IPage page, @Param(Constants.WRAPPER) Wrapper<LiveRoomRecord> wrapper);

	List<Map<String, Object>> selectLiveRoomRecordGroup(IPage<Map<String, Object>> page, @Param("userId") Long userId, @Param("type") Integer type);

	List<LiveRoomRecordVO> selectLiveRoomRecordList(@Param("userId") Long userId, @Param("type") Integer type, @Param("begTime") LocalDateTime begTime, @Param("endTime") LocalDateTime endTime);

	List<Long> getLiveRoomRoomRecord(@Param("userIdList") List<Long> userIdList);

	List<LiveRoomRecordVO> selectLiveRoomRecord(@Param(Constants.WRAPPER) Wrapper<LiveRoomRecord> wrapper);

	List<LiveCustomizeContentVO> getAnchorAchievementValueList(@Param("userId") Long userId, @Param("isOpenLivePriority") boolean isOpenLivePriority, @Param("startTime") String startTime, @Param("endTime") String endTime, @Param("pageSize") Integer pageSize, @Param("liveClassifyId") Long liveClassifyId);

	List<LivePlaybackRecordVO> getLivePlaybackRecord(@Param("page") IPage<LivePlaybackRecordVO> page, @Param(Constants.WRAPPER) Wrapper<LiveRoomRecord> wrapper);
}
