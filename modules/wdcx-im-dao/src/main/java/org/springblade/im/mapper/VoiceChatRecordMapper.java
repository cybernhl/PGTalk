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
import org.springblade.im.live.dto.LeaderboardSearchDTO;
import org.springblade.im.live.dto.VoiceChatRecordSearchDTO;
import org.springblade.im.live.entity.VoiceChatRecord;
import org.springblade.im.live.vo.LeaderboardVO;
import org.springblade.im.live.vo.VoiceChatRecordVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 声聊记录 Mapper 接口
 *
 * @author BladeX
 * @since 2021-03-23
 */
public interface VoiceChatRecordMapper extends BaseMapper<VoiceChatRecord> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param wrapper
	 * @return
	 */
	List<VoiceChatRecordVO> selectVoiceChatRecordPage(IPage page, @Param(Constants.WRAPPER) Wrapper<VoiceChatRecordSearchDTO> wrapper);

	List<Map<String, Object>> selectVoiceChatRecordGroup(IPage<Map<String, Object>> page, @Param("userId") Long userId);

	List<VoiceChatRecordVO> selectVoiceChatRecordList(@Param("userId") Long userId, @Param("begTime") LocalDateTime begTime, @Param("endTime") LocalDateTime endTime);

	BigDecimal selectTotalInCome(@Param("userId")Long userId);

	List<LeaderboardVO> selectVoiceChatLeaderboard(@Param("dto") LeaderboardSearchDTO dto);

	List<LeaderboardVO> selectOneselfVoiceChatLeaderboard(IPage page,@Param("userId") Long userId);

	List<VoiceChatRecordVO> selectVoiceChatRecordPage(@Param(Constants.WRAPPER) Wrapper<VoiceChatRecordSearchDTO> wrapper);

}
