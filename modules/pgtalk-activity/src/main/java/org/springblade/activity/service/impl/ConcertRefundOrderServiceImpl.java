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
package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import org.springblade.activity.model.vo.ConcertRefundVO;
import org.springblade.activity.service.IConcertOrderService;
import org.springblade.activity.service.IConcertRefundOrderService;
import org.springblade.activity.service.IConcertRefundRuleService;
import org.springblade.activity.service.IConcertTicketService;
import org.springblade.activity.utils.MessageFactory;
import org.springblade.common.enums.OrderType;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.coupon.enums.CouponStatus;
import org.springblade.coupon.feign.ICouponClient;
import org.springblade.im.activity.entity.ConcertRefundOrder;
import org.springblade.im.activity.entity.ConcertRefundRule;
import org.springblade.im.activity.vo.UserConcertTicketInfoVO;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.dto.TransactionDTO;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.mapper.ConcertRefundOrderMapper;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 演唱會退票記錄 服务实现类
 *
 * @author BladeX
 * @since 2022-03-23
 */
@Service
public class ConcertRefundOrderServiceImpl extends ServiceImpl<ConcertRefundOrderMapper, ConcertRefundOrder> implements IConcertRefundOrderService {

	@Autowired
	private IConcertOrderService concertOrderService;
	@Autowired
	private IConcertRefundRuleService concertRefundRuleService;
	@Autowired
	private IFinanceClient financeClient;
	@Autowired
	private ICouponClient couponClient;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;
	@Autowired
	private IConcertTicketService concertTicketService;

	/**
	 * 獲取退票詳情
	 * @param userId
	 * @param orderNo
	 * @return
	 */
	@Override
	public Result<ConcertRefundVO> calculateRefund(Long userId, String orderNo) {
		UserConcertTicketInfoVO userConcertTicketInfoDetail = concertOrderService.getUserConcertTicketInfoDetail(userId, orderNo);
		if (Func.isEmpty(userConcertTicketInfoDetail)) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		if (!YesNoEnum.是.getCode().equals(userConcertTicketInfoDetail.getIfRefund()) || PayStatus.SUCCESS.getCode() != userConcertTicketInfoDetail.getPayStatus()) {
			return Result.createFail(TipConstant.CAN_T_REFUND);
		}
		ConcertRefundRule refundTicketRule = concertRefundRuleService.getRefundTicketRule(userConcertTicketInfoDetail.getActivityId(), userConcertTicketInfoDetail.getActivityDate());
		if (Func.isEmpty(refundTicketRule)) {
			return Result.createFail(TipConstant.CAN_T_REFUND);
		}
		// 支付金額
		BigDecimal payment = userConcertTicketInfoDetail.getRealMoney();
		// 手續費
		BigDecimal handlingFee = calculateRefundMoney(refundTicketRule, payment);
		// 退款金額
		BigDecimal refundAmount = MoneyFormatUtils.sub(payment, handlingFee, 0, BigDecimal.ROUND_HALF_UP);
		if (refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
			refundAmount = BigDecimal.ZERO;
		}
		return Result.data(new ConcertRefundVO()
			.setAccompany(userConcertTicketInfoDetail.getAccompany())
			.setHandlingFee(handlingFee)
			.setOrderNo(userConcertTicketInfoDetail.getOrderNo())
			.setRefundAmount(refundAmount)
			.setPayment(payment)
			.setTicketType(userConcertTicketInfoDetail.getTicketType())
		);
	}

	/**
	 * 計算手續費
	 * @param refundTicketRule
	 * @param realMoney
	 * @return
	 */
	private BigDecimal calculateRefundMoney(ConcertRefundRule refundTicketRule, BigDecimal realMoney) {
		if (refundTicketRule.getFeeType() == 1) {
			// 手续费 比例
			BigDecimal scale = MoneyFormatUtils.div(refundTicketRule.getHandlingFee(), new BigDecimal("100"), MoneyFormatUtils.MONEY4_PRECISION);
			return MoneyFormatUtils.mul(realMoney, scale, 0, BigDecimal.ROUND_HALF_UP);
		} else {
			return refundTicketRule.getHandlingFee();
		}
	}

	@Override
	@GlobalTransactional
	public Result refundTicketOrder(Long userId, String orderNo) {
		UserConcertTicketInfoVO userConcertTicketInfoDetail = concertOrderService.getUserConcertTicketInfoDetail(userId, orderNo);
		if (Func.isEmpty(userConcertTicketInfoDetail)) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		if (PayStatus.SUCCESS.getCode() != userConcertTicketInfoDetail.getPayStatus()) {
			return Result.fail(TipConstant.ERROR);
		}
		if (!YesNoEnum.是.getCode().equals(userConcertTicketInfoDetail.getIfRefund()) || PayStatus.SUCCESS.getCode() != userConcertTicketInfoDetail.getPayStatus()) {
			return Result.createFail(TipConstant.CAN_T_REFUND);
		}
		ConcertRefundRule refundTicketRule = concertRefundRuleService.getRefundTicketRule(userConcertTicketInfoDetail.getActivityId(), userConcertTicketInfoDetail.getActivityDate());
		if (Func.isEmpty(refundTicketRule)) {
			return Result.createFail(TipConstant.CAN_T_REFUND);
		}
		// 支付金額
		BigDecimal payment = userConcertTicketInfoDetail.getRealMoney();
		// 手續費
		BigDecimal handlingFee = calculateRefundMoney(refundTicketRule, payment);
		// 退款金額
		BigDecimal refundAmount = MoneyFormatUtils.sub(payment, handlingFee, 0, BigDecimal.ROUND_HALF_UP);
		if (refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
			refundAmount = BigDecimal.ZERO;
		}
		ConcertRefundOrder concertRefundOrder = new ConcertRefundOrder();
		concertRefundOrder.setUserId(userConcertTicketInfoDetail.getUserId());
		concertRefundOrder.setBusinessId(userConcertTicketInfoDetail.getBusinessId());
		concertRefundOrder.setName(userConcertTicketInfoDetail.getFullName());
		concertRefundOrder.setOrderNo(userConcertTicketInfoDetail.getOrderNo());
		concertRefundOrder.setTicketType(userConcertTicketInfoDetail.getTicketType());
		concertRefundOrder.setConcertType(userConcertTicketInfoDetail.getType());
		concertRefundOrder.setPayment(payment);
		concertRefundOrder.setHandlingFee(handlingFee);
		concertRefundOrder.setRefundAmount(refundAmount);
		concertRefundOrder.setPayType(userConcertTicketInfoDetail.getPayType());
		concertRefundOrder.setAccompany(userConcertTicketInfoDetail.getAccompany());
		concertRefundOrder.setPayTime(userConcertTicketInfoDetail.getPayTime());
		LocalDateTime now = LocalDateTime.now();
		concertRefundOrder.setCreateTime(now);
		concertRefundOrder.setUpdateTime(now);
		boolean save = this.save(concertRefundOrder);
		if (save) {
			// 更新訂單狀態
			concertOrderService.updateUserConcertOrderStatus(userId, orderNo, 4);
			// 更新票據庫存
			concertTicketService.updateConcertTicketStock(userConcertTicketInfoDetail.getActivityId(), userConcertTicketInfoDetail.getTicketId(), true);
			// 交易
			TransactionDTO transactionDTO = new TransactionDTO();
			transactionDTO.setUserId(userConcertTicketInfoDetail.getBusinessId());
			transactionDTO.setDestId(userId);
			transactionDTO.setFromWalletType(WalletAccountEnum.商家账户.getCode());
			transactionDTO.setAmount(refundAmount);
			transactionDTO.setDestWalletType(WalletAccountEnum.普通账户.getCode());
			transactionDTO.setContent(userConcertTicketInfoDetail.getActivityName());
			transactionDTO.setRecordId(orderNo);
			transactionDTO.setFromMoneyDirect(-1);
			transactionDTO.setFromMoneyType(MoneyTypeEnum.演唱會退票支出.getCode());
			transactionDTO.setDestMoneyDirect(1);
			transactionDTO.setDestMoneyType(MoneyTypeEnum.演唱會退票收入.getCode());
			R transaction = financeClient.transaction(transactionDTO);
			if (!transaction.isSuccess()) {
				throw new ServiceException(transaction.getMsg());
			}
			if (Func.isNotBlank(userConcertTicketInfoDetail.getCouponId())) {
				couponClient.updateUserCouponStatus(userId, userConcertTicketInfoDetail.getCouponId(), CouponStatus.USABLE.getCode(), OrderType.Concert.getCode(), orderNo);
			}
			ImUser user = PGTalkUserCache.getImUser(userId);
			ImMessage msg = msgFactory.concertRefundNotice(user, userConcertTicketInfoDetail.getActivityName(), refundAmount, orderNo);
			producerManger.sendForwardAndStoreMsg(msg, userId);
		}
		return Result.status(save);
	}
}
