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
package org.springblade.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.user.dto.UpdateCreditCardDTO;
import org.springblade.im.user.dto.UserCreditCardDTO;
import org.springblade.im.user.entity.UserCreditCard;
import org.springblade.im.user.vo.CreditCardVO;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 信用卡 服务类
 *
 * @author BladeX
 * @since 2021-09-11
 */
public interface IUserCreditCardService extends IService<UserCreditCard> {

	boolean isExistCreditCard(Long userId, String cardNo);

	UserCreditCard getCreditCard(Long userId, Long id);

	Result<List<CreditCardVO>> getCreditCardList(Long userId);

	Result<UserCreditCard> getCreditCardDetail(Long userId, Long id);

	Result bandingUserCreditCard(Long userId, UserCreditCardDTO userCreditCard);

	Result<Map<String, Object>> saveUserCreditCard(Long userId, UserCreditCardDTO userCreditCard);

	Result updateUserCreditCard(Long userId, UpdateCreditCardDTO userCreditCard);

	Result removeUserCreditCard(Long userId, Long id, String payPwd);

	Result setDefaultBankCard(Long userId, Long id);

	boolean deleteUserCreditCard(Long userId);
}
