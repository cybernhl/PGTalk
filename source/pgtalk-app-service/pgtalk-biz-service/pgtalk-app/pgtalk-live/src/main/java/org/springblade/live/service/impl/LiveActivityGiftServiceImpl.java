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
import org.springblade.common.enums.IsEnable;
import org.springblade.im.live.entity.LiveActivityGift;
import org.springblade.im.mapper.LiveActivityGiftMapper;
import org.springblade.live.model.vo.LiveActivityGiftInfoVO;
import org.springblade.live.service.ILiveActivityGiftService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 直播活動禮物 服务实现类
 *
 * @author BladeX
 * @since 2022-12-16
 */
@Service
public class LiveActivityGiftServiceImpl extends ServiceImpl<LiveActivityGiftMapper, LiveActivityGift> implements ILiveActivityGiftService {

    @Override
    @Cacheable(value = "LiveActivityGiftListCache#86400", key = "#activityId")
    public List<LiveActivityGiftInfoVO> getLiveActivityGiftList(Long activityId) {
        return this.lambdaQuery()
                .eq(LiveActivityGift::getActivityId, activityId)
                .eq(LiveActivityGift::getStatus, IsEnable.enabled.getCode())
                .orderByAsc(LiveActivityGift::getSort, LiveActivityGift::getCreateTime)
                .list().stream().map(LiveActivityGiftInfoVO::of).collect(Collectors.toList());
    }

    @Override
    @Cacheable(cacheNames = "LiveActivityGiftCache#86400", key = "#giftId")
    public LiveActivityGift getLiveActivityGift(Long giftId) {
        return this.lambdaQuery().eq(LiveActivityGift::getId, giftId).eq(LiveActivityGift::getStatus, IsEnable.enabled.getCode()).one();
    }
}
