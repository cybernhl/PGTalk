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
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;


/**
 * Wallet Feign接口类
 *
 * @author Chill
 */
@FeignClient(
	value = LauncherConstant.APPLICATION_IM_ADMIN_NAME
)
public interface IHoldingCurrencyCashBackClient {

	String API_PREFIX = "/client";
	String generateRebatesRecord = API_PREFIX + "/generateRebatesRecord";
	String grantHoldingCurrencyRebates = API_PREFIX + "/grantHoldingCurrencyRebates";

	/**
     * 生成返利记录
	 *
	 * @return
     */
	@GetMapping(generateRebatesRecord)
	R generateRebatesRecord();

	/**
	 * 发放返利
	 *
	 * @return
	 */
	@GetMapping(grantHoldingCurrencyRebates)
	R grantHoldingCurrencyRebates();
}
