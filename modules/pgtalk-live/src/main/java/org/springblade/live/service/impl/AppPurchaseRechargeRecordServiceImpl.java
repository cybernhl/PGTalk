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
package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.AllArgsConstructor;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.live.entity.AppPurchaseProduct;
import org.springblade.im.live.entity.AppPurchaseRechargeRecord;
import org.springblade.im.mapper.AppPurchaseRechargeRecordMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.live.model.dto.AppleOrderDTO;
import org.springblade.live.model.dto.ApplePayDTO;
import org.springblade.common.mq.ProducerManger;
import org.springblade.live.service.IAppPurchaseProductService;
import org.springblade.live.service.IAppPurchaseRechargeRecordService;
import org.springblade.live.utils.MessageFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 应用内购充值记录 服务实现类
 *
 * @author BladeX
 * @since 2021-05-31
 */
@Service
@AllArgsConstructor
public class AppPurchaseRechargeRecordServiceImpl extends ServiceImpl<AppPurchaseRechargeRecordMapper, AppPurchaseRechargeRecord> implements IAppPurchaseRechargeRecordService {

	private IAppPurchaseProductService appPurchaseProductService;

	private IAppUserClient userService;

	private MessageFactory msgFactory;

	private ProducerManger producerManger;


	/**
	 * 生成预订单
	 *
	 * @author Tyd
	 * @date 2020/6/9 17:05
	 */
	@Override
	public Result buildPayOrder(AppleOrderDTO appleOrder) {
		String orderId = IdWorker.getTimeId();
		AppPurchaseProduct appleProduct = appPurchaseProductService.getAppleProduct(appleOrder.getProductId());
		if (Func.isNull(appleProduct)) {
			return Result.createFail("充值商品不存在");
		}
		AppPurchaseRechargeRecord appleRechargeRecord = new AppPurchaseRechargeRecord();
		appleRechargeRecord.setId(orderId);
		appleRechargeRecord.setUserId(appleOrder.getUserId());
		appleRechargeRecord.setProductId(appleProduct.getProductId());
		appleRechargeRecord.setRechargeAmount(appleProduct.getRechargeAmount());
		appleRechargeRecord.setReceivedAmount(appleProduct.getReceivedAmount());
		appleRechargeRecord.setStatus(0);
		appleRechargeRecord.setCreateTime(LocalDateTime.now());
		appleRechargeRecord.setUpdateTime(LocalDateTime.now());
		this.save(appleRechargeRecord);
		return Result.createSuccessData(orderId);
	}

	/**
	 * 处理充值
	 *
	 * @author Tyd
	 * @date 2020/6/9 17:33
	 */
	@Override
	@RedisLock(value = "HandlingAppleRecharge:", param = "#applePay.userId")
	public Result handlingRecharge(ApplePayDTO applePay, String productId) {

		// 再次校验
		AppPurchaseRechargeRecord appleRechargeRecord = getById(applePay.getPlatformOrderId());
		if (Func.isEmpty(appleRechargeRecord)) {
			return Result.createFail("订单不存在");
		} else if (Func.isNotEmpty(appleRechargeRecord) && appleRechargeRecord.getStatus() == 1) {
			return Result.createFail("订单已处理");
		}

		AppPurchaseProduct appleProduct = appPurchaseProductService.getAppleProduct(productId);
		if (Func.isEmpty(appleProduct)) {
			return Result.createFail("充值商品不存在");
		}
		// 到账金额
		BigDecimal receivedAmount = appleProduct.getReceivedAmount();
		Long userId = applePay.getUserId();
		appleRechargeRecord.setStatus(1);
		appleRechargeRecord.setTransactionId(applePay.getTransactionId());
		this.updateById(appleRechargeRecord);
		ImUser user = PGTalkUserCache.getImUser(userId);
		ImMessage msg =  msgFactory.rechargeNotice(userId, "apple", receivedAmount,user);
		producerManger.sendForwardAndStoreMsg(msg, userId);
		return Result.createSimpleSuccess(TipConstant.RECHARGE_SUCCESS);
	}
}
