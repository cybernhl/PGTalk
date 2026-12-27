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
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.live.entity.LiveBlack;
import org.springblade.im.live.vo.LiveBlackVO;
import org.springblade.im.mapper.LiveBlackMapper;
import org.springblade.live.model.dto.SubscribeDTO;
import org.springblade.live.service.ILiveBlackService;
import org.springblade.live.service.LiveFansService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 直播黑名單 服务实现类
 *
 * @author BladeX
 * @since 2022-01-21
 */
@Service
public class LiveBlackServiceImpl extends ServiceImpl<LiveBlackMapper, LiveBlack> implements ILiveBlackService {
	@Autowired
	private LiveFansService liveFansService;

	/**
	 * 查詢出黑名單
	 *
	 * @return
	 */
	@Override
	public List<LiveBlackVO> getBlackList(Long userId) {
		return baseMapper.selectUserLiveBlackPage(userId);
	}

	/**
	 * 添加黑名單
	 *
	 * @param userId
	 * @param anchorId
	 */
	@Override
	public boolean submit(Long userId, long anchorId) {
		QueryWrapper<LiveBlack> query = new QueryWrapper<>();
		query.lambda().eq(LiveBlack::getUserId,userId).eq(LiveBlack::getAnchorId,anchorId);
		Integer one = baseMapper.selectCount(query);
		if (one != 0) {
			return true;
		}
		LiveBlack liveBlack = new LiveBlack();
		liveBlack.setUserId(userId);
		liveBlack.setAnchorId(anchorId);
		LocalDateTime now = LocalDateTime.now();
		liveBlack.setCreateTime(now);
		liveBlack.setUpdateTime(now);
		boolean save = save(liveBlack);
		if (save) {
			SubscribeDTO subscribe = new SubscribeDTO();
			subscribe.setLiveUserId(anchorId);
			subscribe.setSubscribe(0);
			subscribe.setReceiveMsg(0);
			liveFansService.subscribe(userId, subscribe);
		}
		return save;
	}

	/**
	 * 是否是黑名單
	 *
	 * @param userId
	 * @param anchorId
	 */
	@Override
	public boolean isBlack(long userId, long anchorId) {
		LiveBlack liveBlack = new LiveBlack();
		liveBlack.setAnchorId(anchorId);
		liveBlack.setUserId(userId);
		liveBlack = getOne(new QueryWrapper<>(liveBlack));
		return liveBlack != null;
	}

	/**
	 * 刪除黑名單
	 *
	 * @param userId
	 * @param anchorId
	 */
	@Override
	public boolean removeBlack(Long userId, long anchorId) {
		LiveBlack liveBlack = new LiveBlack();
		liveBlack.setAnchorId(anchorId);
		liveBlack.setUserId(userId);
		return remove(new QueryWrapper<>(liveBlack));
	}
}
