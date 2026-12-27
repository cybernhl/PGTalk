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
package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.secure.utils.AuthUtil;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.IMConstants;
import org.springblade.im.mapper.UserBankCardMapper;
import org.springblade.im.service.IUserBankCardService;
import org.springblade.im.user.dto.UserBankCardDTO;
import org.springblade.im.user.entity.UserBankCard;
import org.springblade.im.user.feign.IUserBankCardClient;
import org.springblade.im.user.vo.UserBankCardVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 *  服务实现类
 *
 * @author BladeX
 * @since 2020-11-02
 */
@Service
public class UserBankCardServiceImpl extends ServiceImpl<UserBankCardMapper, UserBankCard> implements IUserBankCardService {

	@Autowired
	private IUserBankCardClient userBankCardClient;

	@Override
	public IPage<UserBankCardVO> selectUserBankCardPage(IPage<UserBankCardVO> page, UserBankCardDTO userBankCard) {
		QueryWrapper<UserBankCard> queryWrapper = new QueryWrapper<>();
		queryWrapper
			.like(Func.isNotBlank(userBankCard.getNickName()), "u.nickName", userBankCard.getNickName())
			.eq(Func.isNotEmpty(userBankCard.getStatus()), "ubc.status", userBankCard.getStatus())
			.lambda()
			.eq(Func.isNotEmpty(userBankCard.getUserId()), UserBankCard::getUserId, userBankCard.getUserId())
			.like(Func.isNotBlank(userBankCard.getBankBranchName()), UserBankCard::getBankBranchName, userBankCard.getBankBranchName())
			.like(Func.isNotBlank(userBankCard.getAccount()), UserBankCard::getAccount, userBankCard.getAccount())
			.like(Func.isNotBlank(userBankCard.getBankName()), UserBankCard::getBankName, userBankCard.getBankName())
			.like(Func.isNotBlank(userBankCard.getCardNo()), UserBankCard::getCardNo, userBankCard.getCardNo())
			.between(Func.isNotEmpty(userBankCard.getStartTime()) && Func.isNotEmpty(userBankCard.getEndTime()), UserBankCard::getCreateTime, userBankCard.getStartTime(), userBankCard.getEndTime())
			.orderByDesc(UserBankCard::getCreateTime)
		;
		return page.setRecords(baseMapper.selectUserBankCardPage(page, queryWrapper));
	}

	@Override
	public R review(UserBankCard userBankCard) {
		userBankCard.setOperator(AuthUtil.getUserName());
		userBankCard.setReviewTime(LocalDateTime.now());
		if (userBankCard.getStatus() == 0) {
			return R.fail("請選擇審核結果");
		}
		boolean flag = this.saveOrUpdate(userBankCard);
		// 发送审核通知
		userBankCardClient.sendUserBankCardNotice(userBankCard.getUserId(), userBankCard.getStatus(),IMConstants.MSG_TYPE_BANK_CARD, userBankCard.getRemark());
		return R.status(flag);
	}
}
