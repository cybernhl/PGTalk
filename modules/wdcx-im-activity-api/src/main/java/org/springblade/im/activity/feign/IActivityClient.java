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
package org.springblade.im.activity.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.activity.entity.Activity;
import org.springblade.im.activity.entity.ActivityTime;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Activity Feign接口类
 *
 * @author Chill
 */
@FeignClient(
	value = LauncherConstant.APPLICATION_IM_ADMIN_NAME
)
public interface IActivityClient {

	String API_PREFIX = "/client";
	String Activity_List = API_PREFIX + "/activity-list";
	String Activity_Time_List = API_PREFIX + "/activity-time-list";
	String Talk_Money_Consumer_List = API_PREFIX + "/talk-money-consumer";
	String Settlement_Popularize_Reward = API_PREFIX + "/settlement-popularize-reward";
	String Give_Out_Rewards = API_PREFIX + "/give-out-rewards";
	String SEND_ACTIVITY_START_NOTICE = API_PREFIX + "/send-activity-start-notice";
	String HAND_LING_EXPIRED_COUPON_CAMPAIGNS = API_PREFIX + "/hand-ling-expired-coupon-campaigns";
	String SEND_CONCERT_TICKET_REVIEW_NOTICE = API_PREFIX + "/sendConcertTicketReviewNotice";
	String HANDLING_EXPIRED_BIG_CONCERT_ACTIVITY = API_PREFIX + "/handling-expired-big-concert-activity";
	String HANDLING_EXPIRED_CONCERT_ACTIVITY = API_PREFIX + "/handling-expired-concert-activity";
	String HANDLING_EXPIRED_CONCERT_ORDER = API_PREFIX + "/handling-expired-concert-order";
	String HANDLING_EXPIRED_COUPON_TEMPLATE = API_PREFIX + "/handling-expired-coupon-template";

	/**
	 * 获取活動列表
	 *
	 * @return
	 */
	@GetMapping(Activity_List)
	R<List<Activity>> activityList();

	/**
	 * 获取活動時間列表
	 *
	 * @param activityId
	 * @return
	 */
	@GetMapping(Activity_Time_List)
	R<List<ActivityTime>> activityTimeList(@RequestParam("activityId") Long activityId);

	@GetMapping(SEND_ACTIVITY_START_NOTICE)
	R sendActivityStartNotice(@RequestParam String params);

	/**
	 * 处理消费奖励
	 * @param date
	 * @return
	 */
	@PostMapping(Talk_Money_Consumer_List)
    R processingConsumptionAward(@RequestParam String date);

	/**
	 * 处理推广结算
	 * @param date
	 * @return
	 */
	@PostMapping(Settlement_Popularize_Reward)
    R settlementPopularizeReward(@RequestParam String date);

	/**
	 * 推广结算发奖
	 * @return
	 */
	@PostMapping(Give_Out_Rewards)
	R giveOutRewards();

	/**
	 * 處理過期優惠券活動
	 */
	@GetMapping(HAND_LING_EXPIRED_COUPON_CAMPAIGNS)
	R handlingExpiredCouponCampaigns();

	/**
	 * 演唱會身心障礙優惠票審核通知
	 *
	 */
	@GetMapping(value = SEND_CONCERT_TICKET_REVIEW_NOTICE)
	void sendConcertTicketReviewNotice(
		@RequestParam("userId") Long userId,
		@RequestParam("auditStatus") Integer auditStatus,
		@RequestParam("auditRemark") String auditRemark,
		@RequestParam("auditTime") String auditTime);

	/**
	 * 處理過期大型演唱會
	 */
	@GetMapping(HANDLING_EXPIRED_BIG_CONCERT_ACTIVITY)
	R handlingExpiredBigConcertActivity();

	/**
	 * 處理過期校園演唱會
	 */
	@GetMapping(HANDLING_EXPIRED_CONCERT_ACTIVITY)
	R handlingExpiredConcertActivity();

	/**
	 * 處理過期未付款訂單審核狀態
	 */
	@GetMapping(HANDLING_EXPIRED_CONCERT_ORDER)
	R handlingExpiredConcertOrder();

	@GetMapping(HANDLING_EXPIRED_COUPON_TEMPLATE)
	R handlingExpiredCouponTemplate();
}
