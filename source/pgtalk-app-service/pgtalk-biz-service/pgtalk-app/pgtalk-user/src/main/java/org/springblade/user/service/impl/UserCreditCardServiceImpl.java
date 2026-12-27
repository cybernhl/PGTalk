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
package org.springblade.user.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.mapper.UserCreditCardMapper;
import org.springblade.im.user.dto.UpdateCreditCardDTO;
import org.springblade.im.user.dto.UserCreditCardDTO;
import org.springblade.im.user.entity.UserCreditCard;
import org.springblade.im.user.vo.CreditCardVO;
import org.springblade.user.service.IUserCreditCardService;
import org.springblade.user.service.UserPayService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 信用卡 服务实现类
 *
 * @author BladeX
 * @since 2021-09-11
 */
@Service
public class UserCreditCardServiceImpl extends ServiceImpl<UserCreditCardMapper, UserCreditCard> implements IUserCreditCardService {

	@Autowired
	private UserPayService userPayService;

	@Autowired
	private IUserCreditCardService userCreditCardService;

	@Override
	public boolean isExistCreditCard(Long userId, String cardNo) {
		return this.lambdaQuery().eq(UserCreditCard::getUserId, userId).eq(UserCreditCard::getCardNo, cardNo).count() > 0;
	}

	@Override
	public UserCreditCard getCreditCard(Long userId, Long id) {
		return this.lambdaQuery().eq(UserCreditCard::getUserId, userId).eq(UserCreditCard::getId, id).one();
	}

	@Override
	public Result<List<CreditCardVO>> getCreditCardList(Long userId) {
		List<UserCreditCard> list = this.list(Wrappers.<UserCreditCard>query()
			.select("id", "CONCAT('**** **** **** ',RIGHT(card_no,4)) as card_no", "card_name", "sort")
			.lambda().eq(UserCreditCard::getUserId, userId).orderByDesc(UserCreditCard::getSort));
		return Result.data(list.stream().map(creditCard -> {
			CreditCardVO creditCardVO = new CreditCardVO();
			creditCardVO.setId(creditCard.getId());
			creditCardVO.setCardNo(creditCard.getCardNo());
			creditCardVO.setCardName(creditCard.getCardName());
			creditCardVO.setSort(creditCard.getSort());
			return creditCardVO;
		}).collect(Collectors.toList()));
	}

	@Override
	public Result<UserCreditCard> getCreditCardDetail(Long userId, Long id) {
		UserCreditCard userCreditCard = this.getOne(Wrappers.<UserCreditCard>query()
			.select("id", "CONCAT('**** **** **** ',RIGHT(card_no,4)) as card_no", "card_name", "sort", "month", "year", "security_code")
			.lambda()
			.eq(UserCreditCard::getUserId, userId).eq(UserCreditCard::getId, id));
		if (Func.isEmpty(userCreditCard)) {
			return Result.createFail(TipConstant.ACCOUNT_NOT_FOUND);
		}
		return Result.data(userCreditCard);
	}

	@Override
	public Result bandingUserCreditCard(Long userId, UserCreditCardDTO userCreditCard) {
		String cardNo = userCreditCard.getCardNo().replaceAll("\\s*", "");
		// 该用户是否绑定相同的信用卡
		if (isExistCreditCard(userId, cardNo)) {
			return Result.createFail(TipConstant.ACCOUNT_HAS_BEEN_BOUND);
		}
		return userCreditCardService.saveUserCreditCard(userId, userCreditCard);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Result<Map<String, Object>> saveUserCreditCard(Long userId, UserCreditCardDTO userCreditCard) {
		String cardNo = userCreditCard.getCardNo().replaceAll("\\s*", "");
		Integer sort = userCreditCard.getSort();
		if (1 == sort) {
			this.lambdaUpdate().eq(UserCreditCard::getUserId, userId).set(UserCreditCard::getSort, 0).update();
		}
		LocalDateTime now = LocalDateTime.now();
		UserCreditCard creditCard = new UserCreditCard();
		BeanUtils.copyProperties(userCreditCard, creditCard);
		creditCard.setCardNo(cardNo);
		creditCard.setSort(sort);
		creditCard.setRemark("");
		creditCard.setUserId(userId);
		creditCard.setCreateTime(now);
		creditCard.setUpdateTime(now);
		this.save(creditCard);

		Map<String, Object> resultMap = Maps.newHashMap();
		resultMap.put("id", creditCard.getId());
		resultMap.put("cardNo", getHideBankCardNum(creditCard.getCardNo()));
		resultMap.put("cardName", creditCard.getCardName());
		return Result.data(resultMap);
	}

	public static String getHideBankCardNum(String bankCardNum) {
		int length = bankCardNum.length();
		String asterisk = "**** **** **** ";
		if (length > 4) {
			String endNum = bankCardNum.substring(length - 4, length);
			return asterisk + endNum;
		}
		return asterisk + bankCardNum;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Result updateUserCreditCard(Long userId, UpdateCreditCardDTO userCreditCard) {
		Result validatePayPwd = userPayService.validatePayPwd(userId, userCreditCard.getPayPwd());
		if (!validatePayPwd.isSuccess()) {
			return validatePayPwd;
		}
		UserCreditCard creditCard = this.getById(userCreditCard.getId());
		if (Objects.isNull(creditCard) || !userId.equals(creditCard.getUserId())) {
			return Result.createFail(TipConstant.NOT_ALLOW);
		}
		Integer sort = userCreditCard.getSort();
		if (1 == sort) {
			this.lambdaUpdate().eq(UserCreditCard::getUserId, userId).set(UserCreditCard::getSort, 0).update();
		}
		LocalDateTime now = LocalDateTime.now();
		creditCard.setUpdateTime(now);
		creditCard.setSort(sort);
		creditCard.setSecurityCode(userCreditCard.getSecurityCode());
		creditCard.setYear(userCreditCard.getYear());
		creditCard.setMonth(userCreditCard.getMonth());
		creditCard.setCardName(userCreditCard.getCardName());
		this.updateById(creditCard);
		return Result.createSimpleSuccess(TipConstant.SUBMIT_SUCCESS_REVIEWING);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Result removeUserCreditCard(Long userId, Long id, String payPwd) {
		Result validatePayPwd = userPayService.validatePayPwd(userId, payPwd);
		if (!validatePayPwd.isSuccess()) {
			return validatePayPwd;
		}
		UserCreditCard creditCard = this.getById(id);
		if (Objects.isNull(creditCard) || !userId.equals(creditCard.getUserId())) {
			return Result.createFail(TipConstant.NOT_ALLOW);
		}
		this.removeById(id);
		return Result.createSimpleSuccess(TipConstant.DEL_SUCCESS);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Result setDefaultBankCard(Long userId, Long id) {
		UserCreditCard creditCard = getById(id);
		if (Objects.isNull(creditCard) || !userId.equals(creditCard.getUserId())) {
			return Result.createFail(TipConstant.NOT_ALLOW);
		}
		this.lambdaUpdate().eq(UserCreditCard::getUserId, userId).set(UserCreditCard::getSort, 0).update();
		creditCard.setSort(1);
		creditCard.setUpdateTime(LocalDateTime.now());
		this.updateById(creditCard);
		return Result.createSimpleSuccess(TipConstant.SUCCESS);
	}

	@Override
	public boolean deleteUserCreditCard(Long userId) {
		return this.remove(Wrappers.<UserCreditCard>lambdaQuery().eq(UserCreditCard::getUserId, userId));
	}
}
