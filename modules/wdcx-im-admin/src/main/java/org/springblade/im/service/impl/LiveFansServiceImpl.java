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
package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.redis.cache.BladeStringRedis;
import org.springblade.im.live.entity.LiveFans;
import org.springblade.im.live.entity.LiveRoom;
import org.springblade.im.mapper.LiveFansMapper;
import org.springblade.im.service.ILiveFansService;
import org.springblade.im.service.ILiveRoomService;
import org.springblade.im.live.vo.LiveFansVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 *  服务实现类
 *
 * @author BladeX
 * @since 2021-01-22
 */
@Service
public class LiveFansServiceImpl extends ServiceImpl<LiveFansMapper, LiveFans> implements ILiveFansService {

	@Autowired
	private BladeStringRedis bladeStringRedis;
	@Autowired
	private ILiveRoomService liveRoomService;

	@Override
	public IPage<LiveFansVO> selectLiveFansPage(IPage<LiveFansVO> page, LiveFansVO liveFans) {
		return page.setRecords(baseMapper.selectLiveFansPage(page, liveFans));
	}

	@Override
	public List<Map<String, Object>> selectUserLiveFansCount(List<Long> userIdList) {
		return baseMapper.selectUserLiveFansCount(userIdList);
	}

	private List<Long> getFansList(Long userId) {
		List<LiveFans> list = this.lambdaQuery().eq(LiveFans::getIsSubscribe, 1).eq(LiveFans::getIsReceiveMsg, 1).eq(LiveFans::getLiveUserId, userId).list();
		return list.stream().map(LiveFans::getFansUserId).collect(Collectors.toList());
	}

	@Override
	public void refreshLiveFansCache() {
		List<LiveRoom> list = liveRoomService.lambdaQuery().list();
		for (LiveRoom liveRoom : list) {
			List<Long> liveFans = getFansList(liveRoom.getUserId());
			if (liveFans.size() == 0) {
				continue;
			}
			Set<String> set = liveFans.stream().map(item -> item.toString()).collect(Collectors.toSet());
			String[] array = set.toArray(new String[]{});
			bladeStringRedis.sAdd("LiveFans:" + liveRoom.getUserId(), array);
		}
	}
}
