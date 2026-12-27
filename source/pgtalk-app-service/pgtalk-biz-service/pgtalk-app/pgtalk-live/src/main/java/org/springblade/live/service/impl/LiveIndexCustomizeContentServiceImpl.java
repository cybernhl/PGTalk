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

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.IndexModelType;
import org.springblade.common.enums.IsEnable;
import org.springblade.im.live.entity.LiveFans;
import org.springblade.im.live.entity.LiveIndexCustomizeContent;
import org.springblade.im.live.entity.LiveRoom;
import org.springblade.im.live.enums.LiveStatus;
import org.springblade.im.live.enums.RoomStatus;
import org.springblade.im.live.enums.RoomType;
import org.springblade.im.live.vo.LiveCustomizeContentVO;
import org.springblade.im.mapper.LiveIndexCustomizeContentMapper;
import org.springblade.live.service.ILiveIndexCustomizeContentService;
import org.springblade.live.service.LiveFansService;
import org.springblade.live.service.LiveRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 直播首頁自定義內容 服务实现类
 *
 * @author BladeX
 * @since 2022-03-07
 */
@Service
public class LiveIndexCustomizeContentServiceImpl extends ServiceImpl<LiveIndexCustomizeContentMapper, LiveIndexCustomizeContent> implements ILiveIndexCustomizeContentService {

	@Autowired
	private LiveFansService liveFansService;
	@Autowired
	private LiveRoomService liveRoomService;


	@Cacheable(cacheNames = "LiveIndexCustomizeContentCache#86400", key = "#modelType")
	public List<LiveCustomizeContentVO> getLiveIndexCustomizeContent(Integer modelType, Integer pageSize) {
		return this.lambdaQuery().eq(LiveIndexCustomizeContent::getStatus, IsEnable.enabled.getCode())
			.eq(LiveIndexCustomizeContent::getModelType, modelType).orderByAsc(LiveIndexCustomizeContent::getSort)
			.last("Limit " + pageSize)
			.list()
			.stream().map(item -> {
				LiveCustomizeContentVO liveCustomizeContentVO = new LiveCustomizeContentVO();
				liveCustomizeContentVO.setAnchorId(item.getAnchorId());
				liveCustomizeContentVO.setName(item.getName());
				liveCustomizeContentVO.setAvatar(item.getAvatar());
				liveCustomizeContentVO.setSign(item.getSign());
				liveCustomizeContentVO.setIsSubscribe(false);
				liveCustomizeContentVO.setRoomStatus(RoomStatus.REST.getStatus());
				liveCustomizeContentVO.setSort(item.getSort());
				return liveCustomizeContentVO;
			}).collect(Collectors.toList());
	}

	@Override
	public List<LiveCustomizeContentVO> getLiveIndexCustomizeLiveList(Long userId, Integer modelType, Integer pageSize) {
		List<LiveCustomizeContentVO> liveIndexCustomizeContent = getLiveIndexCustomizeContent(modelType, pageSize);
		List<Long> anchorId = liveIndexCustomizeContent.stream().map(LiveCustomizeContentVO::getAnchorId).collect(Collectors.toList());
		if (anchorId.size() > 0) {
			if (IndexModelType.正在熱播.getCode() == modelType) {
				Map<Long, List<LiveRoom>> openLiveAnchorIds = liveRoomService.getOpenLiveAnchorIds(anchorId).stream().collect(Collectors.groupingBy(LiveRoom::getUserId));
				return liveIndexCustomizeContent.stream()
					.peek(item -> {
						LiveRoom liveRoom = Optional.ofNullable(openLiveAnchorIds.get(item.getAnchorId()))
							.filter(list -> list.size() > 0)
							.map(list -> list.get(0)).orElse(new LiveRoom()
								.setLiveStatus(LiveStatus.FINISHED.getStatus())
								.setRoomType(RoomType.common.getType())
								.setRoomStatus(RoomStatus.REST.getStatus())
							);
						item.setRoomStatus(liveRoom.getRoomStatus());
						item.setRoomType(liveRoom.getRoomType());
						item.setLiveStatus(liveRoom.getLiveStatus());
					})
					.sorted(Comparator.comparing(LiveCustomizeContentVO::getRoomStatus, Comparator.reverseOrder()).thenComparing(LiveCustomizeContentVO::getSort))
					.collect(Collectors.toList());
			}
			List<Long> subscribeAnchorIdList = liveFansService.getSubscribeList(anchorId, userId).parallelStream().map(LiveFans::getLiveUserId).collect(Collectors.toList());
			return liveIndexCustomizeContent.stream()
				.peek(item -> item.setIsSubscribe(subscribeAnchorIdList.contains(item.getAnchorId())))
				.collect(Collectors.toList());
		}
		return liveIndexCustomizeContent;
	}
}
