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

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.ibatis.annotations.Param;
import org.springblade.im.live.dto.LeaderboardSearchDTO;
import org.springblade.im.live.entity.LiveConsumptionRecord;
import org.springblade.im.live.vo.LeaderboardVO;
import org.springblade.im.live.vo.LiveActivityGiftUserVO;
import org.springblade.im.live.vo.LiveConsumptionRecordVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 直播消费记录 Mapper 接口
 *
 * @author BladeX
 * @since 2021-01-18
 */
public interface LiveConsumptionRecordMapper extends BaseMapper<LiveConsumptionRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param liveConsumptionRecord
	 * @return
	 */
	List<LiveConsumptionRecordVO> selectLiveConsumptionRecordPage(IPage page, LiveConsumptionRecordVO liveConsumptionRecord);

	Integer selectUserCount(@Param("anchorId") Long anchorId, @Param("liveId") Long liveId, @Param("userId") Long userId, @Param("consumptionType") Integer consumptionType);

	BigDecimal selectSumByRecordId(@Param("liveRecordId") long liveRecordId, @Param("consumptionType") Integer consumptionType);

	List<Map<String,Object>> selectSumConsumeByRecordId(@Param("liveRecordId") long liveRecordId, @Param("consumptionType") Integer consumptionType);

	List<LiveConsumptionRecord> selectByLiveRecordList(@Param("userId") Long userId, @Param("liveRecordList") List<Long> liveRecordList, @Param("consumptionType") Integer consumptionType);

	List<LiveConsumptionRecordVO> selectLiveConsumptionRecord(IPage<LiveConsumptionRecordVO> page, @Param("liveRecordId") Long liveRecordId);

	List<LeaderboardVO> selectLiveLeaderboard(@Param("dto") LeaderboardSearchDTO dto);

	List<LeaderboardVO> getIndexLiveLeaderboard(@Param("dto") LeaderboardSearchDTO dto);

	List<LiveActivityGiftUserVO> getActivityGiftLeaderboard(@Param("page") IPage<LiveActivityGiftUserVO> page, @Param("activityId") Long activityId, @Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);
}
