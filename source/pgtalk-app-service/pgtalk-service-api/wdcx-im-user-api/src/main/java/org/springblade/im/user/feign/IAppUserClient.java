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
package org.springblade.im.user.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.mp.support.BladePage;
import org.springblade.core.tool.api.R;
import org.springblade.im.user.dto.LoginDTO;
import org.springblade.im.user.dto.NearbyBusinessSearchDTO;
import org.springblade.im.user.dto.UserCreditCardDTO;
import org.springblade.im.user.dto.RandomUserDTO;
import org.springblade.im.user.entity.*;
import org.springblade.im.user.vo.AppRegionVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutionException;

/**
 * AppUser Feign接口类
 *
 * @author Chill
 */
@FeignClient(
	value = LauncherConstant.APPLICATION_IM_USER_NAME
)
public interface IAppUserClient {

	String API_PREFIX = "/client";
	String LOGIN = API_PREFIX + "/login";
	String GET_USER_INFO = API_PREFIX + "/get-user-info";
	String DELETE_TOP = API_PREFIX + "/delete-top";
	String UPDATE_USER = API_PREFIX + "/update-user";
	String GET_USER_MAP = API_PREFIX + "/get-user-map";
	String GET_USER_SETTING = API_PREFIX + "/get-user-setting";
	String GET_BUSINESS_BY_USER_ID = API_PREFIX + "/get-business-by-user-id";
	String VALIDATE_PAY_PWD = API_PREFIX + "/validate-pay-pwd";
	String GET_USER_BANK_CARD_LIST = API_PREFIX + "/get-user-bank-card-list";
	String GET_USER_REAL_AUTH = API_PREFIX + "/get-user-real-auth";
	String GET_BANK_CARD = API_PREFIX + "/get-bank-card";
	String SEND_REMITTANCE_NOTICE = API_PREFIX + "/send-remittance-notice";
	String FIND_USER_BY_PHONE = API_PREFIX + "/find-user-by-phone";
	String GET_BUSINESS_PAGE = API_PREFIX + "/get-business-page";
	String BATCH_GET_USER_INFO = API_PREFIX + "/batch-get-user-info";
	String GET_USER_CREDIT_CARD = API_PREFIX + "/get-user-credit-card";
	String GET_MERCHANT_LIST = API_PREFIX + "/get-merchant-list";
	String IS_EXIST_DELETE = API_PREFIX + "/is-exist-delete";
	String GET_USER_PHONE = API_PREFIX + "/get-user-phone";
	String GET_USER_SETTING_BY_ID = API_PREFIX + "/get-user-setting-by-id";
	String GET_BUSINESS_CATEGORY_LIST = API_PREFIX + "/get-business-category-list";
	String GET_RANDOM_USER_LIST = API_PREFIX + "/get-random-user-list";
	String UPDATE_RANDOM_USER_INFO = API_PREFIX + "/update-random-user-info";
	String IS_EXIST_CREDIT_CARD = API_PREFIX + "/is-exist-credit-card";
	String SAVE_USER_CREDIT_CARD = API_PREFIX + "/save-user-credit-card";
	String APP_REGION = API_PREFIX + "/app-region";



	/**
	 * 登录
	 *
	 * @param loginDTO
	 * @return
	 */
	@PostMapping(LOGIN)
	R<ImUser> login(@RequestBody LoginDTO loginDTO);

	/**
	 * 获取用户信息
	 *
	 * @param userId
	 * @return
	 */
	@PostMapping(GET_USER_INFO)
	R<ImUser> getImUser(@RequestParam Long userId);

	/**
	 * 删除置顶
	 * @param userId
	 * @param destId
	 * @param destType
	 * @return
	 */
	@PostMapping(DELETE_TOP)
	R<ImUser> deleteTop(@RequestParam long userId, @RequestParam long destId, @RequestParam int destType);

	/**
	 * 修改用户
	 * @param user
	 * @return
	 */
	@PostMapping(UPDATE_USER)
	R updateUser(@RequestBody ImUser user);

	/**
	 * 获取用户map
	 * @param ids
	 * @param pageNo
	 * @return
	 */
	@PostMapping(GET_USER_MAP)
	R<BladePage<Map<String, Object>>> getUserMap(@RequestParam String ids, @RequestParam Integer pageNo);

	/**
	 * 获取用户信息
	 *
	 * @param userId
	 * @return
	 */
	@PostMapping(GET_USER_SETTING)
	R<UserSetting> getUserSetting(@RequestParam Long userId);

	/**
	 * 获取商家
	 * @param userId
	 * @param status
	 * @return
	 */
	@PostMapping(GET_BUSINESS_BY_USER_ID)
	R<Business> getBusinessByUserId(@RequestParam Long userId, @RequestParam Integer status);

	/**
	 * 校验支付密码
	 * @param userId
	 * @param payPwd
	 * @return
	 */
	@PostMapping(VALIDATE_PAY_PWD)
	R validatePayPwd(@RequestParam Long userId, @RequestParam String payPwd);

	/**
	 * 获取银行卡
	 *
	 * @param userId
	 * @return
	 */
	@PostMapping(GET_USER_BANK_CARD_LIST)
	R<List<UserBankCard>> getUserBankCardList(@RequestParam Long userId);

	@PostMapping(GET_BANK_CARD)
	R<UserBankCard> getBankCard(@RequestParam Long userId,@RequestParam String cardNo);

	@PostMapping(GET_USER_REAL_AUTH)
	R<UserRealAuth> getUserRealAuth(@RequestParam Long userId);

	@PostMapping(SEND_REMITTANCE_NOTICE)
	R sendRemittanceNotice();

	@PostMapping(FIND_USER_BY_PHONE)
	R<ImUser> findUserByPhone(@RequestParam String mobile);

	@PostMapping(BATCH_GET_USER_INFO)
	R<List<ImUser>> batchGetUserInfo(@RequestBody List<String> userIdList) throws ExecutionException, InterruptedException;

	@PostMapping(GET_BUSINESS_PAGE)
	R<List<Map<String, Object>>> getBusinessPage(@RequestParam String name, @RequestParam Set<String> memberIdList, @RequestParam Integer pageNo);

	@PostMapping(GET_MERCHANT_LIST)
	R<BladePage<Map<String, Object>>> getMerchantList(@RequestBody NearbyBusinessSearchDTO nearbyBusinessSearchDTO);

	@PostMapping(GET_USER_CREDIT_CARD)
	R<UserCreditCard> getCreditCard(@RequestParam Long userId, @RequestParam Long creditCardId);

	@PostMapping(IS_EXIST_DELETE)
    R<Boolean> isExistDelete(@RequestParam String mobile);

	@PostMapping(GET_USER_PHONE)
	R<Boolean> getUserPhone(@RequestParam Long userId);

	@PostMapping(GET_USER_SETTING_BY_ID)
	R<UserSetting> getUserSettingById(@RequestParam Long userId);

	@PostMapping(GET_BUSINESS_CATEGORY_LIST)
	R<Map<String, String>> getBusinessCategoryList();

	@PostMapping(GET_RANDOM_USER_LIST)
	R<List<ImUser>> getRandomUserList(@RequestBody RandomUserDTO dto);

	@GetMapping(UPDATE_RANDOM_USER_INFO)
	R updateRandomUserInfo();

	@PostMapping(IS_EXIST_CREDIT_CARD)
    R<Boolean> isExistCreditCard(@RequestParam Long userId, @RequestParam String cardNo);

	@PostMapping(SAVE_USER_CREDIT_CARD)
	R<Map<String, Object>> saveUserCreditCard(@RequestParam Long userId, @RequestBody UserCreditCardDTO userCreditCard);

	@GetMapping(APP_REGION)
	R<List<AppRegionVO>> appRegion();
}
