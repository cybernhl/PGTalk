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
public class IpBlackListProvider {

	private static final List<String> DEFAULT_AUTH_URL = new ArrayList<>();

	private static final List<String> DEFAULT_SKIP_URL = new ArrayList<>();

	static {
		DEFAULT_AUTH_URL.add("/pgPay/**");
		DEFAULT_AUTH_URL.add("/pgRecharge/**");
		DEFAULT_AUTH_URL.add("/thirdActivityApi/**");
		DEFAULT_AUTH_URL.add("/sendMsgApi/sendMsg");
		DEFAULT_AUTH_URL.add("/authApi/**");
		DEFAULT_AUTH_URL.add("/v1/openApi/**");

		DEFAULT_SKIP_URL.add("/pgPay/error");
		DEFAULT_SKIP_URL.add("/pgPay/page");
	}

	/**
	 * 默认无需鉴权的API
	 */
	public static List<String> getDefaultSkipUrl() {
		return DEFAULT_SKIP_URL;
	}

	/**
	 * 默认鉴权的API
	 */
	public static List<String> getDefaultAuthUrl() {
		return DEFAULT_AUTH_URL;
	}
}
