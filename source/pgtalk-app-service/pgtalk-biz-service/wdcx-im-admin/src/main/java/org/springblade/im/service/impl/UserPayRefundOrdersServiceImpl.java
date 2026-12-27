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
import org.springblade.core.tool.utils.Func;
import org.springblade.im.third.dto.UserPayRefundOrdersDTO;
import org.springblade.im.third.entity.UserPayRefundOrders;
import org.springblade.im.mapper.UserPayRefundOrdersMapper;
import org.springblade.im.service.IUserPayRefundOrdersService;
import org.springblade.im.third.vo.UserPayRefundOrdersVO;
import org.springframework.stereotype.Service;

/**
 * 用户退款订单表 服务实现类
 *
 * @author BladeX
 * @since 2020-09-01
 */
@Service
public class UserPayRefundOrdersServiceImpl extends ServiceImpl<UserPayRefundOrdersMapper, UserPayRefundOrders> implements IUserPayRefundOrdersService {

	@Override
	public IPage<UserPayRefundOrdersVO> selectUserPayRefundOrdersPage(IPage<UserPayRefundOrdersVO> page, UserPayRefundOrdersDTO userPayRefundOrders) {

		QueryWrapper<UserPayRefundOrders> queryWrapper = new QueryWrapper<>();
		queryWrapper
			.like(Func.isNotBlank(userPayRefundOrders.getName()), "name", userPayRefundOrders.getName())
			.eq(Func.isNotEmpty(userPayRefundOrders.getUserId()), "p.user_id", userPayRefundOrders.getUserId())
			.between(Func.isNotEmpty(userPayRefundOrders.getStartTime()) && Func.isNotEmpty(userPayRefundOrders.getEndTime()), "p.create_time", userPayRefundOrders.getStartTime(), userPayRefundOrders.getEndTime())
			.lambda()
			.eq(Func.isNotEmpty(userPayRefundOrders.getBusinessId()), UserPayRefundOrders::getBusinessId, userPayRefundOrders.getBusinessId())
			.eq(Func.isNotBlank(userPayRefundOrders.getRefundState()), UserPayRefundOrders::getRefundState, userPayRefundOrders.getRefundState())
			.eq(Func.isNotBlank(userPayRefundOrders.getOutTradeNo()), UserPayRefundOrders::getOutTradeNo, userPayRefundOrders.getOutTradeNo())
			.eq(Func.isNotBlank(userPayRefundOrders.getTransactionId()), UserPayRefundOrders::getTransactionId, userPayRefundOrders.getTransactionId())
			.eq(Func.isNotBlank(userPayRefundOrders.getRefundId()), UserPayRefundOrders::getRefundId, userPayRefundOrders.getRefundId())
			.eq(Func.isNotBlank(userPayRefundOrders.getOutRefundNo()), UserPayRefundOrders::getOutRefundNo, userPayRefundOrders.getOutRefundNo())
			.orderByDesc(UserPayRefundOrders::getCreateTime)
		;
		return page.setRecords(baseMapper.selectUserPayRefundOrdersPage(page, queryWrapper));
	}

}
