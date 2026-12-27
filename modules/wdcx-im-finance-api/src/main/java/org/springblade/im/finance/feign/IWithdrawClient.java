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
package org.springblade.im.finance.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.finance.entity.Withdraw;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * Withdraw Feign接口类
 *
 * @author Chill
 */
@FeignClient(
	value = LauncherConstant.APPLICATION_IM_ADMIN_NAME
)
public interface IWithdrawClient {

	String API_PREFIX = "/client";
	String WITHDRAW_LIST = API_PREFIX + "/withdraw-list";
	String WITHDRAW = API_PREFIX + "/withdraw";


	/**
	 * 获取提现列表
	 *
	 * @return
	 * @param status
	 */
	@GetMapping(WITHDRAW_LIST)
	R<List<Withdraw>> withdrawList(@RequestParam Integer status);

	/**
	 * 发起结账
	 *
	 * @param checkoutPeriod
	 * @return
	 */
	@GetMapping(WITHDRAW)
	R withdraw(@RequestParam Integer checkoutPeriod);
}
