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
package org.springblade.gateway.provider;

import java.util.ArrayList;
import java.util.List;

/**
 * 鉴权配置
 *
 * @author Chill
 */
public class AppAuthProvider {

	public static final String TARGET = "/**";
	public static final String REPLACEMENT = "";
	public static final String AUTH_KEY = "token";
	private static final List<String> DEFAULT_SKIP_URL = new ArrayList<>();
	private static final List<String> DEFAULT_AUTH_URL = new ArrayList<>();

	static {
		DEFAULT_SKIP_URL.add("/v2/api-docs/**");

		// 静态资源
		DEFAULT_SKIP_URL.add("/js/**");
		DEFAULT_SKIP_URL.add("/image/**");
		DEFAULT_SKIP_URL.add("/css/**");

		DEFAULT_SKIP_URL.add("/common/**");
		DEFAULT_SKIP_URL.add("/webPayAuth/**");

		// 运营活动
		DEFAULT_SKIP_URL.add("/version/**");
		DEFAULT_SKIP_URL.add("/advert/index");
		DEFAULT_SKIP_URL.add("/advert/detail");
		DEFAULT_SKIP_URL.add("/announcement/index");
		DEFAULT_SKIP_URL.add("/announcement/detail");
		DEFAULT_SKIP_URL.add("/feedback/save");
		DEFAULT_SKIP_URL.add("/feedback/index");

		// 银行回调
		DEFAULT_SKIP_URL.add("/linerecharge/callback");
		DEFAULT_SKIP_URL.add("/linerecharge/yx/callback");
		DEFAULT_SKIP_URL.add("/linerecharge/tx/callback");
		DEFAULT_SKIP_URL.add("/linerecharge/zx/callback");

		// LinePay回调
		DEFAULT_SKIP_URL.add("/linerecharge/linePayCallbackPage");
		DEFAULT_SKIP_URL.add("/diamond-purchase-product/linePayCallback");
		DEFAULT_SKIP_URL.add("/piPayCallback/**");

		// 第三方
		DEFAULT_SKIP_URL.add("/pgPay/**");
		DEFAULT_SKIP_URL.add("/authApi/**");
		DEFAULT_SKIP_URL.add("/sendMsgApi/**");
		DEFAULT_SKIP_URL.add("/api/jz/**");
		DEFAULT_SKIP_URL.add("/lalamove/notify");
		DEFAULT_SKIP_URL.add("/v1/openApi/**");

		// 用户
		DEFAULT_SKIP_URL.add("/loginAuth/**");
		DEFAULT_SKIP_URL.add("/chat/getValidateNum");

		// 信用卡
		DEFAULT_SKIP_URL.add("/creditCard/callback/**");
		DEFAULT_SKIP_URL.add("/creditCardCallback/**");

		// 直播声聊
		DEFAULT_SKIP_URL.add("/live/identifyYellow/callback/**");
		DEFAULT_SKIP_URL.add("/live/realTimeMessage/callback/**");
		DEFAULT_SKIP_URL.add("/live/liveScreencast/callback/**");
		DEFAULT_SKIP_URL.add("/live/liveSharing/**");

		DEFAULT_AUTH_URL.add("/pgTalk-user/**");
		DEFAULT_AUTH_URL.add("/pgTalk-activity/**");
		DEFAULT_AUTH_URL.add("/pgTalk-feed/**");
		DEFAULT_AUTH_URL.add("/pgTalk-friend/**");
		DEFAULT_AUTH_URL.add("/pgTalk-group/**");
		DEFAULT_AUTH_URL.add("/pgTalk-live/**");
		DEFAULT_AUTH_URL.add("/pgTalk-third/**");
		DEFAULT_AUTH_URL.add("/pgTalk-operation/**");
		DEFAULT_AUTH_URL.add("/pgTalk-finance/**");
		DEFAULT_AUTH_URL.add("/pgTalk-movie/**");
		DEFAULT_AUTH_URL.add("/wmsMobilePro/**");
		DEFAULT_AUTH_URL.add("/pgTalk-creditCard/**");
		DEFAULT_AUTH_URL.add("/pgTalk-coupon/**");
	}

	/**
	 * 默认无需鉴权的API
	 */
	public static List<String> getDefaultSkipUrl() {
		return DEFAULT_SKIP_URL;
	}

	/**
	 * 默认需鉴权的API
	 */
	public static List<String> getDefaultAuthUrl() {
		return DEFAULT_AUTH_URL;
	}

}
