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
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.third.dto.UserPayOrdersDTO;
import org.springblade.im.third.entity.UserPayOrders;
import org.springblade.im.mapper.UserPayOrdersMapper;
import org.springblade.im.service.IUserPayOrdersService;
import org.springblade.im.third.vo.UserPayOrdersVO;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 用户支付订单表 服务实现类
 *
 * @author BladeX
 * @since 2020-09-01
 */
@Service
public class UserPayOrdersServiceImpl extends ServiceImpl<UserPayOrdersMapper, UserPayOrders> implements IUserPayOrdersService {

	@Override
	public IPage<UserPayOrdersVO> selectUserPayOrdersPage(IPage<UserPayOrdersVO> page, UserPayOrdersDTO userPayOrders) {

		QueryWrapper<UserPayOrders> queryWrapper = new QueryWrapper<>();
		queryWrapper
			.like(Func.isNotBlank(userPayOrders.getName()), "name", userPayOrders.getName())
			.eq(Func.isNotEmpty(userPayOrders.getUserId()), "p.user_id", userPayOrders.getUserId())
			.between(Func.isNotEmpty(userPayOrders.getStartTime()) && Func.isNotEmpty(userPayOrders.getEndTime()), "p.create_time", userPayOrders.getStartTime(), userPayOrders.getEndTime())
			.lambda()
			.eq(Func.isNotEmpty(userPayOrders.getBusinessId()), UserPayOrders::getBusinessId, userPayOrders.getBusinessId())
			.eq(Func.isNotBlank(userPayOrders.getTradeState()), UserPayOrders::getTradeState, userPayOrders.getTradeState())
			.eq(Func.isNotBlank(userPayOrders.getOutTradeNo()), UserPayOrders::getOutTradeNo, userPayOrders.getOutTradeNo())
			.eq(Func.isNotBlank(userPayOrders.getTransactionId()), UserPayOrders::getTransactionId, userPayOrders.getTransactionId())
			.orderByDesc(UserPayOrders::getCreateTime)
		;
		return page.setRecords(baseMapper.selectUserPayOrdersPage(page, queryWrapper));
	}

	@Override
	public R cancelExpiredPaymentOrder() {
		Date now = DateUtil.now();
		this.lambdaUpdate().set(UserPayOrders::getTradeState, "CLOSED").eq(UserPayOrders::getTradeState, "NOT_PAY").le(UserPayOrders::getExpireTime, now).update();
		return R.success("取消成功");
	}
}
