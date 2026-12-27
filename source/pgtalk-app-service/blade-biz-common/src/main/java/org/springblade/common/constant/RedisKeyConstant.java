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
package org.springblade.common.constant;

/**
 * Redis通用常量
 *
 * @author Chill
 */
public interface RedisKeyConstant {

	/**
	 * 客服账号
	 */
	String SERVICE_ACCOUNT = "ServiceAccount";

	/**
	 * 客服账号自动回复配置
	 */
	String SERVICE_ACCOUNT_CONFIG = "ServiceAccountConfig:";

	/**
	 * 登录统计 小时
	 */
	String LOGIN_COUNT_HOUR = "LoginCountByHour:";

	/**
	 * 登录统计 天
	 */
	String LOGIN_COUNT_DAY = "LoginCountByDay:";

	/**
	 * 在线统计
	 */
	String ONLINE_USER = "online_*";

	/**
	 * 直播鉴黄
	 */
	String LIVE_IDENTIFY_YELLOW = "LiveIdentifyYellow:";

	/**
	 * 直播投屏
	 */
	String LIVE_SHARE_SCREEN = "LiveShareScreen:";

	/**
	 * 直播录屏
	 */
	String LIVE_RECORDING = "LiveRecording:";

	/**
	 * 外送保證金餘額
	 */
	String DELIVERY_BAIL_BALANCE = "DeliveryBailBalance";

	/**
	 * 關閉鑒黃
	 */
	String CLOSED_DETECT_YELLOW = "ClosedDetectYellow";
}
