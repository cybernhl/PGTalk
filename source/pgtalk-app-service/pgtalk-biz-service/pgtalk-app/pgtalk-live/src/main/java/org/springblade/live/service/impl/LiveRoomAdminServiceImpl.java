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

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.live.entity.LiveRoomAdmin;
import org.springblade.im.mapper.LiveRoomAdminMapper;
import org.springblade.live.cache.LiveCacheManager;
import org.springblade.live.service.ILiveRoomAdminService;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 直播間管理員 服务实现类
 *
 * @author BladeX
 * @since 2022-04-26
 */
@Service
public class LiveRoomAdminServiceImpl extends ServiceImpl<LiveRoomAdminMapper, LiveRoomAdmin> implements ILiveRoomAdminService {

	@Autowired
	private LiveCacheManager liveCacheManager;

	public static final Double USER_ROLE_SCORE = 0.1D;

	@Override
	@Cacheable(cacheNames = "AnchorLiveAdminCache#86400", key = "#anchorId")
	public List<String> getLiveAdmin(Long anchorId) {
		return this.lambdaQuery().eq(LiveRoomAdmin::getAnchorId, anchorId).orderByAsc(LiveRoomAdmin::getCreateTime).list().stream().map(item -> item.getUserId().toString()).collect(Collectors.toList());
	}

	@Override
	@Cacheable(cacheNames = "LiveAdminCache#86400", key = "#anchorId + ':' + #userId")
	public boolean isLiveAdmin(Long userId, Long anchorId) {
		return this.lambdaQuery().eq(LiveRoomAdmin::getUserId, userId).eq(LiveRoomAdmin::getAnchorId, anchorId).last("Limit 1").count() > 0;
	}

	public Integer getLiveAdminCount(Long anchorId) {
		return this.lambdaQuery().eq(LiveRoomAdmin::getAnchorId, anchorId).count();
	}

	@Override
	@RedisLock(value = "LiveAdminOperateLock:", param = "#userId")
	@Caching(evict = {
		@CacheEvict(cacheNames = "LiveAdminCache", key = "#anchorId + ':' + #audienceId", condition = "#result.code == 1"),
		@CacheEvict(cacheNames = "AnchorLiveAdminCache", key = "#anchorId", condition = "#result.code == 1")
	})
	public Result saveLiveAdmin(Long audienceId, Long anchorId) {
		boolean isAdmin = isLiveAdmin(audienceId, anchorId);
		if (isAdmin) {
			return Result.createFail(TipConstant.DO_NOT_APPLY_AGAIN);
		}
		Integer liveAdminCount = getLiveAdminCount(anchorId);
		int count = Func.toInt(ParamCache.getValue(SysConfigEnum.直播小幫手上限.getCode()), 5);
		if (liveAdminCount >= count) {
			return Result.createFailI18n(TipConstant.LIVE_ADMIN_SETTING_LIMIT, count);
		}
		LocalDateTime now = LocalDateTime.now();
		LiveRoomAdmin liveRoomAdmin = new LiveRoomAdmin();
		liveRoomAdmin.setUserId(audienceId);
		liveRoomAdmin.setAnchorId(anchorId);
		liveRoomAdmin.setCreateTime(now);
		liveRoomAdmin.setUpdateTime(now);
		boolean save = this.save(liveRoomAdmin);
		if (save) {
			double score = liveCacheManager.isViewer(anchorId, audienceId) ? USER_ROLE_SCORE : -USER_ROLE_SCORE;
			liveCacheManager.updateViewer(anchorId, audienceId, score);
			return Result.createSimpleSuccess(TipConstant.SETTING_SUCCESS);
		}
		return Result.createFail(TipConstant.SETTING_ERROR);
	}

	@Override
	@RedisLock(value = "LiveAdminOperateLock:", param = "#userId")
	@Caching(evict = {
		@CacheEvict(cacheNames = "LiveAdminCache", key = "#anchorId + ':' + #audienceId", condition = "#result.code == 1"),
		@CacheEvict(cacheNames = "AnchorLiveAdminCache", key = "#anchorId", condition = "#result.code == 1")
	})
	public Result deleteLiveAdmin(Long audienceId, Long anchorId) {
		boolean isAdmin = isLiveAdmin(audienceId, anchorId);
		if (!isAdmin) {
			return Result.createFail(TipConstant.DEL_ERROR);
		}
		boolean remove = this.remove(Wrappers.lambdaQuery(LiveRoomAdmin.class).eq(LiveRoomAdmin::getUserId, audienceId).eq(LiveRoomAdmin::getAnchorId, anchorId));
		if (remove) {
			liveCacheManager.updateViewer(anchorId, audienceId, -USER_ROLE_SCORE);
			return Result.createSimpleSuccess(TipConstant.DEL_SUCCESS);
		}
		return Result.createFail(TipConstant.DEL_ERROR);
	}
}
