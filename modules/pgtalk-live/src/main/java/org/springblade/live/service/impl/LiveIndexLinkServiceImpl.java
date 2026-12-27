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
import org.springblade.common.constant.ParamConstant;
import org.springblade.common.enums.IsEnable;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.live.entity.LiveIndexLink;
import org.springblade.im.live.entity.LiveRoom;
import org.springblade.im.live.entity.LiveRoomRecord;
import org.springblade.im.mapper.LiveIndexLinkMapper;
import org.springblade.live.model.vo.LiveLinkVO;
import org.springblade.live.service.ILiveIndexLinkService;
import org.springblade.live.service.LiveRoomRecordService;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 直播首頁Live連接 服务实现类
 *
 * @author BladeX
 * @since 2022-03-07
 */
@Service
public class LiveIndexLinkServiceImpl extends ServiceImpl<LiveIndexLinkMapper, LiveIndexLink> implements ILiveIndexLinkService {

	@Autowired
	private LiveRoomRecordService liveRoomRecordService;

	@Cacheable(cacheNames = "LiveIndexLinkCache#86400", key = "'live'")
	public LiveLinkVO getLiveLinkVO() {
		return this.lambdaQuery().eq(LiveIndexLink::getStatus, IsEnable.enabled.getCode()).orderByDesc(LiveIndexLink::getCreateTime).last("Limit 1").oneOpt().map(liveIndexLink -> {
			LiveLinkVO liveLinkVO = new LiveLinkVO();
			liveLinkVO.setAnchorId(liveIndexLink.getAnchorId());
			liveLinkVO.setTitle(liveIndexLink.getTitle());
			liveLinkVO.setCover(liveIndexLink.getCover());
			liveLinkVO.setEnableLiveLink(true);
			return liveLinkVO;
		}).orElse(new LiveLinkVO().setEnableLiveLink(false));
	}

	@Override
	public LiveLinkVO getLiveIndexLink() {
		Boolean enableLiveIndexLink = Func.toBoolean(ParamCache.getValue(ParamConstant.ENABLE_LIVE_INDEX_LINK), false);
		if (!enableLiveIndexLink) {
			return new LiveLinkVO().setEnableLiveLink(false);
		}
		LiveLinkVO liveLinkVO = getLiveLinkVO();
		if (!liveLinkVO.getEnableLiveLink()) {
			return liveLinkVO;
		}
		return liveLinkVO
		    .setLink(Optional.ofNullable(liveRoomRecordService.getLastLiveRoomRecord(new LiveRoom().setUserId(liveLinkVO.getAnchorId()), null)).map(LiveRoomRecord::getRecordingUrl).orElse(""))
			.setEnableLiveLink(true);
	}
}
