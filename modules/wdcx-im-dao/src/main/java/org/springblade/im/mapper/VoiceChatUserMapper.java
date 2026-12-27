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
import org.springblade.im.excel.VoiceChatUserExcelVo;
import org.springblade.im.live.entity.VoiceChatUser;
import org.springblade.im.live.vo.VoiceChatUserAppVO;
import org.springblade.im.live.vo.VoiceChatUserVO;

import java.util.List;

/**
 * 声聊主播 Mapper 接口
 *
 * @author BladeX
 * @since 2021-03-23
 */
public interface VoiceChatUserMapper extends BaseMapper<VoiceChatUser> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param wrapper
	 * @return
	 */
	List<VoiceChatUserVO> selectVoiceChatUserPage(@Param("page") IPage page,  @Param(Constants.WRAPPER) Wrapper<VoiceChatUserVO> wrapper);

	List<VoiceChatUserExcelVo> selectVoiceChatUserList(@Param(Constants.WRAPPER) Wrapper<VoiceChatUserVO> wrapper);

	Integer addFansUserCount(@Param("userId") Long userId);

	Integer removeFansUserCount(@Param("userId") Long userId);

	List<VoiceChatUserAppVO> selectDiscoveryUser(IPage<?> page, @Param("userId") Long userId,@Param("type") Integer type,@Param("nickName") String nickName);

	List<VoiceChatUserAppVO> selectRecommendUser(IPage<?> page, @Param("userId") Long userId,@Param("type") Integer type,@Param("nickName") String nickName);

	List<VoiceChatUserAppVO> selectSubscribeUser(IPage<?> page, @Param("userId") Long userId,@Param("type") Integer type,@Param("nickName") String nickName);

	VoiceChatUserAppVO selectVoiceUser(@Param("voiceUserId") Long voiceUserId,@Param("userId") Long userId);

	List<VoiceChatUserVO> exportVoiceChatUser(@Param(Constants.WRAPPER) Wrapper<VoiceChatUserVO> wrapper);

	List<VoiceChatUserVO> selectAgentVoiceChatUserList(@Param("agentId") Long agentId, @Param("userId") Long userId, @Param("nickName") String nickName);

}
