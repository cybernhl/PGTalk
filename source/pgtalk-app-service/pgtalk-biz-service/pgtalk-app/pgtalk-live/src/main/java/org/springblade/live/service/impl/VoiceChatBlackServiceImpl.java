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
package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.im.live.entity.VoiceChatBlack;
import org.springblade.im.live.vo.VoiceChatBlackVO;
import org.springblade.im.mapper.VoiceChatBlackMapper;
import org.springblade.live.service.VoiceChatBlackService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 *  服务实现类
 *
 * @author BladeX
 * @since 2021-05-18
 */
@Service
public class VoiceChatBlackServiceImpl extends ServiceImpl<VoiceChatBlackMapper, VoiceChatBlack> implements VoiceChatBlackService {

	@Override
	public List<VoiceChatBlackVO> getBlackList(Long userId, PageDTO pageDTO) {
		IPage<VoiceChatBlackVO> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		return baseMapper.selectBlackList(page,userId);
	}

	@Override
	public boolean removeBlack(Long userId, long voiceUserId) {
		VoiceChatBlack voiceChatBlack = new VoiceChatBlack();
		voiceChatBlack.setVoiceUserId(voiceUserId);
		voiceChatBlack.setUserId(userId);
		return remove(new QueryWrapper<>(voiceChatBlack));
	}

	@Override
	public boolean submit(Long userId, long voiceUserId) {
		VoiceChatBlack voiceChatBlack = new VoiceChatBlack();
		voiceChatBlack.setVoiceUserId(voiceUserId);
		voiceChatBlack.setUserId(userId);
		VoiceChatBlack one = getOne(new QueryWrapper<>(voiceChatBlack));
		if (one != null) {
			return true;
		}
		voiceChatBlack.setCreateTime(LocalDateTime.now());
		voiceChatBlack.setUpdateTime(LocalDateTime.now());
		return save(voiceChatBlack);
	}

	@Override
	public boolean isBlack (long userId, long voiceUserId) {
		VoiceChatBlack voiceChatBlack = new VoiceChatBlack();
		voiceChatBlack.setVoiceUserId(voiceUserId);
		voiceChatBlack.setUserId(userId);
		voiceChatBlack = getOne(new QueryWrapper<>(voiceChatBlack));
		return voiceChatBlack != null;
	}
}
