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
import org.springblade.core.tool.utils.Func;
import org.springblade.im.live.dto.LeaderboardSearchDTO;
import org.springblade.im.live.entity.LiveModel;
import org.springblade.im.live.vo.LeaderboardVO;
import org.springblade.im.live.vo.LiveCustomizeContentVO;
import org.springblade.im.mapper.LiveModelMapper;
import org.springblade.live.model.enums.LiveContentSorting;
import org.springblade.live.service.ILiveIndexCustomizeContentService;
import org.springblade.live.service.ILiveModelService;
import org.springblade.live.service.LiveConsumptionRecordService;
import org.springblade.live.service.LiveRoomRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 直播內容配置 服务实现类
 *
 * @author BladeX
 * @since 2022-03-07
 */
@Service
public class LiveModelServiceImpl extends ServiceImpl<LiveModelMapper, LiveModel> implements ILiveModelService {

	@Autowired
	private LiveConsumptionRecordService liveConsumptionRecordService;
	@Autowired
	private LiveRoomRecordService liveRoomRecordService;
	@Autowired
	private ILiveIndexCustomizeContentService liveIndexCustomizeContentService;
	@Autowired
	private ILiveModelService liveModelService;

	public static final int LIVE_INDEX_PAGE_SIZE = 9;

	@Override
	@Cacheable(cacheNames = "LiveModelCache#86400", key = "#modelType")
	public LiveModel getLiveModel(Integer modelType) {
		return this.lambdaQuery().eq(LiveModel::getModelType, modelType).last("Limit 1").one();
	}

	@Override
	public List<LiveCustomizeContentVO> getLiveModel(Long userId, Integer modelType, Long liveClassifyId) {
		LiveModel liveModel = liveModelService.getLiveModel(modelType);
		if (Func.isEmpty(liveModel)) {
			return new ArrayList<>();
		}
		Integer contentSorting = liveModel.getContentSorting();
		Integer searchType = liveModel.getSearchType();
		LiveContentSorting liveContentSorting = LiveContentSorting.acquireByCode(contentSorting);
		switch (liveContentSorting) {
			case Customize:
				return liveIndexCustomizeContentService.getLiveIndexCustomizeLiveList(userId, modelType, LIVE_INDEX_PAGE_SIZE);
			case Diamond:
				List<LeaderboardVO> list = liveConsumptionRecordService.liveLeaderboard(new LeaderboardSearchDTO(userId, searchType, IndexModelType.正在熱播.getCode() == modelType || IndexModelType.直播分類.getCode() == modelType, LIVE_INDEX_PAGE_SIZE, liveClassifyId), true);
				return list.stream().map(item -> {
					LiveCustomizeContentVO liveCustomizeContentVO = new LiveCustomizeContentVO();
					liveCustomizeContentVO.setAnchorId(item.getUserId());
					liveCustomizeContentVO.setName(item.getNickName());
					liveCustomizeContentVO.setAvatar(item.getHeadUrl());
					liveCustomizeContentVO.setSign(item.getSign());
					liveCustomizeContentVO.setIsSubscribe(item.getIsSubscribe());
					liveCustomizeContentVO.setRoomStatus(item.getRoomStatus());
					liveCustomizeContentVO.setLiveStatus(item.getLiveStatus());
					return liveCustomizeContentVO;
				}).collect(Collectors.toList());
			case Achievement:
				return liveRoomRecordService.getAnchorAchievementValueList(userId, searchType, IndexModelType.正在熱播.getCode() == modelType || IndexModelType.直播分類.getCode() == modelType, LIVE_INDEX_PAGE_SIZE, liveClassifyId);
			default:
				return new ArrayList<>();
		}
	}
}
