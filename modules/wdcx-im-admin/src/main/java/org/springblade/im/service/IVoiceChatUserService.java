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

import org.springblade.im.model.excel.VoiceChatUserAgentExcelVo;
import org.springblade.im.live.entity.VoiceChatUser;
import org.springblade.im.live.vo.VoiceChatUserVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springblade.im.model.excel.VoiceChatUserExcelVo;

import java.util.List;
import java.util.Set;

/**
 * 声聊主播 服务类
 *
 * @author BladeX
 * @since 2021-03-23
 */
public interface IVoiceChatUserService extends IService<VoiceChatUser> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param voiceChatUser
	 * @return
	 */
	IPage<VoiceChatUserVO> selectVoiceChatUserPage(IPage<VoiceChatUserVO> page, VoiceChatUserVO voiceChatUser);

	VoiceChatUserVO selectVoiceChatUserOne(VoiceChatUserVO voiceChatUser);

	boolean saveUser(VoiceChatUser voiceChatUser);

	boolean saveOrUpdateUser(VoiceChatUser voiceChatUser);

	List<Long> getAgentAnchorList(Long agentId);

    List<VoiceChatUserAgentExcelVo> exportAuthorList(VoiceChatUserVO voiceChatUserVO);

	List<VoiceChatUserExcelVo> exportVoiceChatUserList(VoiceChatUserVO voiceChatUserVO);

	boolean cleanVoiceChatUserAgent(Long anentId);

	List<VoiceChatUserVO> getAgentVoiceChatUserList(Long agentId, Long userId, String nickName);

	List<VoiceChatUser> getVoiceChatUserList(Set<Long> userIds);
}
