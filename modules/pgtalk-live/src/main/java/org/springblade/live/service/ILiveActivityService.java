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
import org.springblade.im.live.entity.LiveActivity;
import org.springblade.im.live.entity.LiveActivityGift;
import org.springblade.im.live.entity.LiveGift;
import org.springblade.im.live.vo.LiveActivityGiftUserVO;
import org.springblade.live.model.dto.GiftRewardDTO;
import org.springblade.live.model.vo.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 直播榜單活動 服务类
 *
 * @author BladeX
 * @since 2022-12-16
 */
public interface ILiveActivityService extends IService<LiveActivity> {

    LiveActivity getLiveActivity(Long activityId);

    LiveActivityDetailVO getLiveActivityPageDetail(Long activityId);

    List<LiveActivity> getLiveActivityList(LocalDateTime now);

    List<LiveActivityInfoVO> getLiveActivityList();

    List<LiveActivityFloatInfoVO> getLiveActivityFloatList();

    Result<GiftLotteryVO> buyGift(Long userId, GiftRewardDTO giftReward);

    LotteryResultVO lottery(Long giftId, String giftSetting);

    BigDecimal transaction(Long userId, Long liveRecordId, Long anchorId, Long randomGiftId, LiveActivityGift gift, BigDecimal price, LiveGift prize);

    PgPage<LiveActivityGiftUserVO> getActivityGiftLeaderboard(Long activityId, PageDTO page);
}
