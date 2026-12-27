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
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.live.entity.LiveGift;
import org.springblade.im.live.entity.LiveRandomGiftPrize;
import org.springblade.im.mapper.LiveRandomGiftPrizeMapper;
import org.springblade.live.model.vo.RandomGiftListVO;
import org.springblade.live.service.ILiveRandomGiftPrizeService;
import org.springblade.live.service.LiveGiftService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * 直播隨機禮物奖品 服务实现类
 *
 * @author BladeX
 * @since 2022-11-07
 */
@Service
public class LiveRandomGiftPrizeServiceImpl extends ServiceImpl<LiveRandomGiftPrizeMapper, LiveRandomGiftPrize> implements ILiveRandomGiftPrizeService {

	@Autowired
	private LiveGiftService liveGiftService;


	@Override
	@Cacheable(cacheNames = "LiveRandomGiftPrizeCache#86400", key = "#giftId")
	public List<LiveRandomGiftPrize> getLiveRandomGiftPrizeList(Long giftId) {
		return this.lambdaQuery().eq(LiveRandomGiftPrize::getGiftId, giftId).orderByDesc(LiveRandomGiftPrize::getBigPrize).list();
	}

	@Override
	public RandomGiftListVO.BigPrizeInfo getLiveRandomGiftBigPrize(Long giftId) {
		List<LiveRandomGiftPrize> liveRandomGiftPrizeList = getLiveRandomGiftPrizeList(giftId);
		Optional<LiveRandomGiftPrize> first = liveRandomGiftPrizeList.stream().filter(item -> item.getBigPrize() == 1).findFirst();
		if (!first.isPresent()) {
			throw new ServiceException("隨機禮物獎勵配置錯誤");
		}
		LiveRandomGiftPrize liveRandomGiftPrize = first.get();
		LiveGift giftInfo = liveGiftService.getGiftInfo(liveRandomGiftPrize.getPrizeId());
		if (Func.isEmpty(giftInfo)) {
			throw new ServiceException("直播禮物配置錯誤");
		}
		return new RandomGiftListVO.BigPrizeInfo(giftInfo.getId(), giftInfo.getName(), giftInfo.getPrice());
	}
}
