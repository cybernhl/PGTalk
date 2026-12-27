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
package org.springblade.live.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.im.live.entity.LiveGift;
import org.springblade.im.live.entity.LiveRandomGift;
import org.springblade.live.model.dto.GiftRewardDTO;
import org.springblade.live.model.vo.GiftLotteryVO;
import org.springblade.live.model.vo.LotteryResultVO;
import org.springblade.live.model.vo.RandomGiftListVO;

import java.math.BigDecimal;

/**
 * 直播隨機禮物 服务类
 *
 * @author BladeX
 * @since 2022-11-07
 */
public interface ILiveRandomGiftService extends IService<LiveRandomGift> {

	/**
	 * 隨機禮物列表
	 * @param pageDTO
	 * @return
	 */
	PgPage<RandomGiftListVO> getLiveRandomGiftList(PageDTO pageDTO);

	/**
	 * 抽獎
	 * @param userId
	 * @param giftReward
	 * @return
	 */
	Result<GiftLotteryVO> lottery(Long userId, GiftRewardDTO giftReward);

	BigDecimal transaction(Long userId, GiftRewardDTO giftReward, Long anchorId, LiveRandomGift gift, BigDecimal price, LiveGift prize);

    LotteryResultVO lottery(Long giftId);

    /**
	 * 隨機禮物
	 * @param giftId
	 * @return
	 */
    LiveRandomGift getLiveRandomGift(Long giftId);
}
