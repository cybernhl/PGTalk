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
package org.springblade.feed.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.feed.model.dto.LifeBlackDTO;
import org.springblade.feed.service.FeedFansService;
import org.springblade.feed.service.IFeedBlackService;
import org.springblade.im.feed.entity.FeedBlack;
import org.springblade.im.mapper.FeedBlackMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 朋友圈黑名單 服务实现类
 *
 * @author BladeX
 * @since 2022-01-21
 */
@Service
public class FeedBlackServiceImpl extends ServiceImpl<FeedBlackMapper, FeedBlack> implements IFeedBlackService {

	@Autowired
	private FeedFansService feedFansService;

    @Override
    @Cacheable(cacheNames = "FeedBlackCache#86400", key = "#userId+'_'+#associateType", unless = "#result?.size() == 0")
    public List<Long> getFeedBlackList(Long userId, Integer associateType) {
        return this.lambdaQuery().eq(FeedBlack::getUserId, userId).eq(FeedBlack::getAssociateType, associateType).list()
                .stream().map(FeedBlack::getAssociateId).collect(Collectors.toList());
    }


    @Override
    @RedisLock(value = "FeedBlackLock:", param = "#lifeBlackDTO.userId")
    @CacheEvict(cacheNames = "FeedBlackCache", key = "#lifeBlackDTO.userId+'_'+#lifeBlackDTO.associateType")
    public boolean saveFeedBlack(LifeBlackDTO lifeBlackDTO) {
        FeedBlack feedBlack = this.lambdaQuery()
                .eq(FeedBlack::getUserId, lifeBlackDTO.getUserId())
                .eq(FeedBlack::getAssociateType, lifeBlackDTO.getAssociateType())
                .eq(FeedBlack::getAssociateId, lifeBlackDTO.getAssociateId())
                .one();
        if (Func.isNotEmpty(feedBlack)) {
            return false;
        }
        feedBlack = new FeedBlack();
        LocalDateTime now = LocalDateTime.now();
        feedBlack.setUserId(lifeBlackDTO.getUserId());
        feedBlack.setAssociateId(lifeBlackDTO.getAssociateId());
        feedBlack.setAssociateType(lifeBlackDTO.getAssociateType());
        feedBlack.setCreateDate(now);
        feedBlack.setUpdateDate(now);
		boolean save = this.save(feedBlack);
		if (save) {
			if (lifeBlackDTO.getAssociateType() == 1) {
				feedFansService.unSubscribe(lifeBlackDTO.getAssociateId(), lifeBlackDTO.getUserId());
			}
		}
		return save;
    }

	@Override
	public boolean isBlack(Long userId, Long friendId) {
		return this.lambdaQuery().eq(FeedBlack::getUserId, userId).eq(FeedBlack::getAssociateId, friendId).eq(FeedBlack::getAssociateType, 1).last("Limit 1").count() > 0;
	}

	@Override
	@CacheEvict(cacheNames = "FeedBlackCache", key = "#userId+'_1'")
	public boolean removeBlack(Long userId, Long friendId) {
		return this.remove(Wrappers.<FeedBlack>lambdaQuery().eq(FeedBlack::getUserId, userId).eq(FeedBlack::getAssociateId, friendId).eq(FeedBlack::getAssociateType, 1));
	}
}
