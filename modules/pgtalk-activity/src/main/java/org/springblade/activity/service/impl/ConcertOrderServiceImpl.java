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

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.springblade.activity.model.dto.ConcertPayOrderDTO;
import org.springblade.activity.model.dto.ConcertTicketOrderDTO;
import org.springblade.activity.model.vo.ConcertPlaceOrderResultVO;
import org.springblade.activity.sender.FanoutSender;
import org.springblade.activity.service.*;
import org.springblade.activity.utils.MessageFactory;
import org.springblade.common.cache.email.EmailCacheManager;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.enums.OrderType;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.dto.CreditCardPaySuccessDTO;
import org.springblade.im.activity.entity.ConcertActivity;
import org.springblade.im.activity.entity.ConcertOrder;
import org.springblade.im.activity.entity.ConcertSchedule;
import org.springblade.im.activity.entity.ConcertTicket;
import org.springblade.im.activity.enums.ConcertTicketType;
import org.springblade.im.activity.enums.ConcertType;
import org.springblade.im.activity.enums.TicketStatus;
import org.springblade.im.activity.vo.ConcertPayOrderResultVO;
import org.springblade.im.activity.vo.UserConcertTicketInfoVO;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.finance.dto.DiscountTransactionDTO;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.live.enums.AuditStatus;
import org.springblade.im.mapper.ConcertOrderMapper;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.im.third.enums.PayType;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.enums.SmsType;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 演唱會訂單 服务实现类
 *
 * @author BladeX
 * @since 2022-02-09
 */
@Service
public class ConcertOrderServiceImpl extends ServiceImpl<ConcertOrderMapper, ConcertOrder> implements IConcertOrderService {

	@Autowired
	private IConcertActivityService concertActivityService;
	@Autowired
	private IConcertTicketService concertTicketService;
	@Autowired
	private TransactionTemplate transactionTemplate;
	@Autowired
	private IAppUserClient appUserClient;
	@Autowired
	private IFinanceClient financeClient;
	@Autowired
	private EmailCacheManager emailCacheManager;
	@Autowired
	private ISchoolStudentMailService schoolStudentMailService;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;
	@Autowired
	private FanoutSender fanoutSender;
	@Autowired
	private IConcertScheduleService concertScheduleService;
	@Autowired
	private IConcertRefundRuleService concertRefundRuleService;

	@Override
	public ConcertOrder getConcertOrder(Long userId, String orderNo) {
		return this.lambdaQuery().eq(Func.isNotEmpty(userId), ConcertOrder::getUserId, userId).eq(ConcertOrder::getId, orderNo).one();
	}

	@Override
	public boolean existConcertOrder(Long userId, Long activity, Long scheduleId, PayStatus payStatus) {
		return this.lambdaQuery().eq(ConcertOrder::getUserId, userId)
			.eq(ConcertOrder::getActivityId, activity)
			.eq(ConcertOrder::getScheduleId, scheduleId)
			.eq(ConcertOrder::getPayStatus, payStatus.getCode())
			.eq(ConcertOrder::getAuditStatus, AuditStatus.SUCCESS.getCode())
			.last("Limit 1").count() > 0;
	}

	private boolean existConcertOrder(Long userId, Long activity, Long scheduleId, Integer[] payStatus) {
		return this.lambdaQuery().eq(ConcertOrder::getUserId, userId)
			.eq(ConcertOrder::getActivityId, activity)
			.in(ConcertOrder::getPayStatus, payStatus)
			.eq(ConcertOrder::getScheduleId, scheduleId)
			.eq(ConcertOrder::getAuditStatus, AuditStatus.SUCCESS.getCode())
			.last("Limit 1").count() > 0;
	}

	@Override
	@RedisLock(value = "PlaceOrderLock:", param = "#userId")
	public Result<ConcertPlaceOrderResultVO> placeOrder(Long userId, ConcertTicketOrderDTO dto) {
		Long activityId = dto.getActivityId();
		ConcertActivity concertActivity = concertActivityService.getConcertActivity(activityId, IsEnable.enabled.getCode());
		if (Func.isEmpty(concertActivity)) {
			return Result.createFail(TipConstant.ERROR);
		}
		Long businessId = concertActivity.getBusinessId();
		String mail = dto.getMail();
		Long ticketId = dto.getTicketId();
		Result<ConcertTicket> concertTicketResult;
		if (ConcertType.校園演唱會.getCode() == concertActivity.getType()) {
			concertTicketResult = checkSchoolConcert(dto, concertActivity);
		} else {
			concertTicketResult = checkBigConcert(dto);
		}
		if (!concertTicketResult.isSuccess()) {
			return Result.createFail(concertTicketResult.getMsg());
		}
		ConcertTicket concertTicket = concertTicketResult.getData();
		if (existConcertOrder(userId, activityId, dto.getScheduleId(), new Integer[]{PayStatus.SUCCESS.getCode(), PayStatus.NO_PAY.getCode()})) {
			return Result.createFail(TipConstant.DO_NOT_APPLY_AGAIN);
		}
		String accompanyTicketName = "";
		BigDecimal price, accompanyPrice, totalAmount;
		if (ConcertType.大型演唱會.getCode() == concertActivity.getType()) {
			price = concertTicket.getPrice();
			if (YesNoEnum.是.getCode().equals(dto.getAccompany())) {
				ConcertTicket accompanyTicket = concertTicketService.getAccompanyTicket(activityId, dto.getScheduleId());
				if (Func.isEmpty(accompanyTicket)) {
					return Result.createFail(TipConstant.ERROR);
				}
				accompanyPrice = accompanyTicket.getPrice();
				accompanyTicketName = accompanyTicket.getTicketName();
			} else {
				accompanyPrice = BigDecimal.ZERO;
			}
			totalAmount = price.add(accompanyPrice);
		} else {
			price = concertTicket.getPrice();
			accompanyPrice = BigDecimal.ZERO;
			totalAmount = concertTicket.getPrice();
		}
		String transactionId = IdWorker.getIdStr();
		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			protected void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				// 嘗試扣減庫存
				concertTicketService.updateConcertTicketStock(activityId, ticketId, false);
				ConcertOrder concertOrder = new ConcertOrder();
				concertOrder.setId(transactionId);
				concertOrder.setUserId(userId);
				concertOrder.setBusinessId(businessId);
				concertOrder.setActivityId(activityId);
				concertOrder.setTicketId(ticketId);
				concertOrder.setScheduleId(concertTicket.getScheduleId());
				concertOrder.setTicketType(concertTicket.getTicketType());
				concertOrder.setFullName(dto.getFullName());
				concertOrder.setIdNumber(dto.getIdNumber());
				concertOrder.setPhone(dto.getPhone());
				concertOrder.setBehindUrl(dto.getBehindUrl());
				concertOrder.setFrontUrl(dto.getFrontUrl());
				concertOrder.setMail(mail);
				concertOrder.setPrice(price);
				concertOrder.setConcertType(concertActivity.getType());
				concertOrder.setScheduleId(dto.getScheduleId());
				concertOrder.setAccompany(dto.getAccompany());
				concertOrder.setAccompanyPrice(accompanyPrice);
				concertOrder.setTotalAmount(totalAmount);
				concertOrder.setPayStatus(PayStatus.NO_PAY.getCode());
				concertOrder.setTicketStatus(TicketStatus.UNUSED.getCode());
				if (ConcertTicketType.身心障礙優惠票.getCode() == concertTicket.getTicketType()) {
					concertOrder.setAuditStatus(AuditStatus.AUDITING.getCode());
				} else {
					concertOrder.setAuditStatus(AuditStatus.SUCCESS.getCode());
				}
				LocalDateTime now = LocalDateTime.now();
				concertOrder.setCreateTime(now);
				concertOrder.setUpdateTime(now);
				boolean save = save(concertOrder);
				if (save && ConcertTicketType.身心障礙優惠票.getCode() != concertTicket.getTicketType()) {
					// 訂單監聽 超時沒付款自動取消
					fanoutSender.sendConcertPlaceOrderMsg(concertOrder, Func.toInt(TimeUnit.MINUTES.toSeconds(30)));
				}
			}
		});
		return Result.data(new ConcertPlaceOrderResultVO()
			.setOrderNo(transactionId)
			.setActivityName(concertActivity.getName())
			.setTicketName(concertTicket.getTicketName())
			.setPrice(price)
			.setTotalAmount(totalAmount)
			.setType(concertActivity.getType())
			.setTicketType(concertTicket.getTicketType())
			.setBusinessId(businessId)
			.setAccompany(dto.getAccompany())
			.setAccompanyPrice(accompanyPrice)
			.setAccompanyTicketName(accompanyTicketName)
		);
	}

	private Result<ConcertTicket> checkSchoolConcert(ConcertTicketOrderDTO dto, ConcertActivity concertActivity) {
		Long activityId = dto.getActivityId();
		String mail = dto.getMail();
		Long ticketId = dto.getTicketId();
		ConcertTicket concertTicket = concertTicketService.getConcertTicket(ticketId);
		if (Func.isEmpty(concertTicket)) {
			return Result.createFail(TipConstant.ERROR);
		}
		if (concertTicket.getRemainNum() == 0) {
			return Result.createFail(TipConstant.TICKETS_ARE_SOLD_OUT);
		}
		if (ConcertTicketType.校外票.getCode() != concertTicket.getTicketType() && !emailCacheManager.checkValidCode(mail, SmsType.演唱會.getCode(), dto.getMailVerifyCode())) {
			return Result.createFail(TipConstant.VALID_CODE_INCORRECT);
		}
		if (ConcertTicketType.學生票.getCode() == concertTicket.getTicketType() || ConcertTicketType.會員票.getCode() == concertTicket.getTicketType()) {
			int index = mail.lastIndexOf("@") + 1;
			String email = mail.substring(index);
			if (!email.equals(concertTicket.getMailService())) {
				return Result.createFail(TipConstant.CONDITIONS_ARE_NOT_MET);
			}
			if (ConcertTicketType.會員票.getCode() == concertTicket.getTicketType()) {
				if (!schoolStudentMailService.checkStudentUnionMember(activityId, dto.getFullName(), dto.getIdNumber(), mail)) {
					return Result.createFail(TipConstant.CONDITIONS_ARE_NOT_MET);
				}
			}
		}
		LocalDate activityDate = concertActivity.getActivityDate();
		if (activityDate.isBefore(LocalDate.now()) || (activityDate.isEqual(LocalDate.now()) && LocalTime.now().isAfter(LocalTime.parse(concertActivity.getEndTime()).minusMinutes(15)))) {
			return Result.createFail(TipConstant.ACTIVITY_IS_OVER);
		}
		return Result.data(concertTicket);
	}

	private Result<ConcertTicket> checkBigConcert(ConcertTicketOrderDTO dto) {
		Long activityId = dto.getActivityId();
		Long ticketId = dto.getTicketId();
		Long scheduleId = dto.getScheduleId();
		ConcertSchedule concertSchedule = concertScheduleService.getConcertSchedule(activityId, scheduleId);
		if (Func.isEmpty(concertSchedule)) {
			return Result.createFail(TipConstant.ERROR);
		}
		ConcertTicket concertTicket = concertTicketService.getConcertTicket(ticketId);
		if (Func.isEmpty(concertTicket)) {
			return Result.createFail(TipConstant.ERROR);
		}
		if (ConcertTicketType.身心障礙陪同票.getCode() == concertTicket.getTicketType()) {
			return Result.createFail(TipConstant.ERROR);
		}
		if (concertTicket.getRemainNum() == 0) {
			return Result.createFail(TipConstant.TICKETS_ARE_SOLD_OUT);
		}
		if (ConcertTicketType.身心障礙優惠票.getCode() == concertTicket.getTicketType()) {
			if (StringUtils.isAnyBlank(dto.getBehindUrl(), dto.getFrontUrl(), dto.getMail(), dto.getPhone())) {
				return Result.createFail(TipConstant.INCOMPLETE_INFORMATION);
			}
		}
		LocalDate activityDate = concertSchedule.getActivityDate();
		if (activityDate.isBefore(LocalDate.now()) || (activityDate.isEqual(LocalDate.now()) && LocalTime.now().isAfter(LocalTime.parse(concertSchedule.getEndTime()).minusMinutes(15)))) {
			return Result.createFail(TipConstant.ACTIVITY_IS_OVER);
		}
		return Result.data(concertTicket);
	}


	@Override
	@GlobalTransactional
	public Result<ConcertPayOrderResultVO> payOrder(Long userId, ConcertPayOrderDTO dto) {
		R validatePayPwd = appUserClient.validatePayPwd(userId, dto.getPayPwd());
		if (!validatePayPwd.isSuccess()) {
			return Result.getResponse(validatePayPwd.getCode(), Kv.create().set("info", validatePayPwd.getMsg()));
		}
		String orderNo = dto.getOrderNo();
		ConcertOrder concertOrder = getConcertOrder(userId, orderNo);
		if (Func.isEmpty(concertOrder)) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		if (AuditStatus.SUCCESS.getCode() != concertOrder.getAuditStatus()) {
			return Result.fail(TipConstant.REVIEWING_NO_SUBMIT);
		}
		if (PayStatus.NO_PAY.getCode() != concertOrder.getPayStatus()) {
			return Result.fail(TipConstant.ORDER_HAS_BEEN_PROCESSED);
		}
		BigDecimal totalAmount = concertOrder.getTotalAmount();
		Long businessId = concertOrder.getBusinessId();
		R<DiscountActivityPayBO> calculateDiscountDeduction = financeClient.calculateCouponDiscountDeduction(userId, businessId, totalAmount, dto.getUsePt(), OrderType.Concert.getCode(), dto.getCouponId());
		if (!calculateDiscountDeduction.isSuccess()) {
			return Result.createFail(calculateDiscountDeduction.getMsg());
		}
		DiscountActivityPayBO discountActivityPayBO = calculateDiscountDeduction.getData();
		BigDecimal realMoney = discountActivityPayBO.getRealMoney();
		if (realMoney.compareTo(BigDecimal.ZERO) < 0) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}
		if (!financeClient.validateBalance(userId, realMoney).getData()) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}
		LocalDateTime now = LocalDateTime.now();
		BigDecimal userPayAfterDiscount = discountActivityPayBO.getUserPayAfterDiscount();
		// 商家实际到账金额 优惠活动后价格减商家承担PT金额
		BigDecimal merchantRealMoney = discountActivityPayBO.getMerchantMoneyAfterDiscount().subtract(discountActivityPayBO.getPtMerchantBearMoney());
		BigDecimal companyBearMoney = discountActivityPayBO.getCompanyBearMoney();
		BigDecimal ptCompanyBearMoney = discountActivityPayBO.getPtCompanyBearMoney();
		BigDecimal discountMoney = discountActivityPayBO.getDiscountMoney();
		BigDecimal ptDiscountMoney = discountActivityPayBO.getPtDiscountMoney();
		// 優惠券折扣
		concertOrder.setCouponId(discountActivityPayBO.getCouponId());
		concertOrder.setCouponDiscountMoney(discountActivityPayBO.getCouponDiscountMoney());
		concertOrder.setUserPayAfterCouponDiscount(discountActivityPayBO.getUserPayAfterCouponDiscount());
		concertOrder.setMerchantMoneyAfterCouponDiscount(discountActivityPayBO.getMerchantMoneyAfterCouponDiscount());
		// 优惠折扣活动
		concertOrder.setDiscount(discountMoney);
		concertOrder.setCompanyBearMoney(companyBearMoney);
		concertOrder.setMerchantBearMoney(discountActivityPayBO.getMerchantBearMoney());
		concertOrder.setUserPayAfterDiscount(userPayAfterDiscount);
		concertOrder.setMerchantMoneyAfterDiscount(discountActivityPayBO.getMerchantMoneyAfterDiscount());
		// PT活动
		concertOrder.setPtDiscountMoney(discountActivityPayBO.getPtDiscountMoney());
		concertOrder.setPtCompanyBearMoney(ptCompanyBearMoney);
		concertOrder.setPtMerchantBearMoney(discountActivityPayBO.getPtMerchantBearMoney());
		// 實際支付金額
		concertOrder.setMerchantRealMoney(merchantRealMoney);
		concertOrder.setRealMoney(realMoney);

		concertOrder.setPayType(PayType.PGP.getCode());
		concertOrder.setPayStatus(PayStatus.SUCCESS.getCode());
		concertOrder.setPayTime(now);
		concertOrder.setUpdateTime(now);
		this.updateById(concertOrder);

		DiscountTransactionDTO transactionDTO = new DiscountTransactionDTO();
		transactionDTO.setUserId(userId);
		transactionDTO.setDestId(businessId);
		transactionDTO.setContent("演唱會");
		transactionDTO.setRecordId(concertOrder.getId());
		transactionDTO.setFromMoneyType(MoneyTypeEnum.演唱會購票支出.getCode());
		transactionDTO.setFromWalletType(WalletAccountEnum.普通账户.getCode());
		transactionDTO.setDestMoneyType(MoneyTypeEnum.演唱會購票收入.getCode());
		transactionDTO.setDestWalletType(WalletAccountEnum.商家账户.getCode());
		transactionDTO.setAmount(totalAmount);
		transactionDTO.setIsCreditCard(false);
		transactionDTO.setRealMoney(realMoney);
		transactionDTO.setDiscountMoney(discountMoney);
		transactionDTO.setPtDiscountMoney(ptDiscountMoney);
		transactionDTO.setCompanyBearMoney(companyBearMoney);
		transactionDTO.setPtCompanyBearMoney(ptCompanyBearMoney);
		transactionDTO.setUserPayAfterDiscount(userPayAfterDiscount);
		transactionDTO.setCouponId(concertOrder.getCouponId());
		transactionDTO.setOrderType(OrderType.Concert.getCode());
		R transaction = financeClient.discountTransaction(transactionDTO);
		if (!transaction.isSuccess()) {
			throw new ServiceException(transaction.getMsg());
		}

		ImUser user = PGTalkUserCache.getImUser(userId);
		ImMessage msg = msgFactory.concertConsumerNotice(user, realMoney, ptDiscountMoney, PayType.PGP.getCode(), concertOrder.getId());
		producerManger.sendForwardAndStoreMsg(msg, userId);

		return Result.data(new ConcertPayOrderResultVO()
			.setOrderNo(concertOrder.getId())
			.setPayment(totalAmount)
			.setRealMoney(concertOrder.getRealMoney())
			.setPayTime(DateUtils.formatDateTime(concertOrder.getPayTime()))
			.setDiscountMoney(discountMoney)
			.setPtDiscountMoney(ptDiscountMoney)
			.setCouponDiscountMoney(concertOrder.getCouponDiscountMoney()));
	}

	@Override
	public R<ConcertPayOrderResultVO> concertCreditCardPaySuccess(CreditCardPaySuccessDTO cardPaySuccessDTO) {
		ConcertOrder concertOrder = getConcertOrder(cardPaySuccessDTO.getUserId(), cardPaySuccessDTO.getOrderNo());
		if (Func.isEmpty(concertOrder)) {
			return R.fail("訂單不存在");
		}
		if (PayStatus.NO_PAY.getCode() != concertOrder.getPayStatus()) {
			return R.fail("訂單已處理");
		}
		DiscountActivityPayBO discountActivityPayBO = JSON.parseObject(cardPaySuccessDTO.getDiscountInfo(), DiscountActivityPayBO.class);
		BigDecimal realMoney = discountActivityPayBO.getRealMoney();
		BigDecimal userPayAfterDiscount = discountActivityPayBO.getUserPayAfterDiscount();
		// 商家实际到账金额 优惠活动后价格减商家承担PT金额
		BigDecimal merchantRealMoney = discountActivityPayBO.getMerchantMoneyAfterDiscount().subtract(discountActivityPayBO.getPtMerchantBearMoney());
		BigDecimal companyBearMoney = discountActivityPayBO.getCompanyBearMoney();
		BigDecimal ptCompanyBearMoney = discountActivityPayBO.getPtCompanyBearMoney();
		BigDecimal discountMoney = discountActivityPayBO.getDiscountMoney();
		BigDecimal ptDiscountMoney = discountActivityPayBO.getPtDiscountMoney();
		// 優惠券折扣
		concertOrder.setCouponId(discountActivityPayBO.getCouponId());
		concertOrder.setCouponDiscountMoney(discountActivityPayBO.getCouponDiscountMoney());
		concertOrder.setUserPayAfterCouponDiscount(discountActivityPayBO.getUserPayAfterCouponDiscount());
		concertOrder.setMerchantMoneyAfterCouponDiscount(discountActivityPayBO.getMerchantMoneyAfterCouponDiscount());
		// 优惠折扣活动
		concertOrder.setDiscount(discountMoney);
		concertOrder.setCompanyBearMoney(companyBearMoney);
		concertOrder.setMerchantBearMoney(discountActivityPayBO.getMerchantBearMoney());
		concertOrder.setUserPayAfterDiscount(userPayAfterDiscount);
		concertOrder.setMerchantMoneyAfterDiscount(discountActivityPayBO.getMerchantMoneyAfterDiscount());
		// PT活动
		concertOrder.setPtDiscountMoney(discountActivityPayBO.getPtDiscountMoney());
		concertOrder.setPtCompanyBearMoney(ptCompanyBearMoney);
		concertOrder.setPtMerchantBearMoney(discountActivityPayBO.getPtMerchantBearMoney());
		// 實際支付金額
		concertOrder.setMerchantRealMoney(merchantRealMoney);
		concertOrder.setRealMoney(realMoney);

		LocalDateTime now = LocalDateTime.now();
		concertOrder.setPayType(PayType.信用卡.getCode());
		concertOrder.setPayStatus(PayStatus.SUCCESS.getCode());
		concertOrder.setPayTime(now);
		concertOrder.setUpdateTime(now);
		this.updateById(concertOrder);

		String orderNo = concertOrder.getId();
		Long userId = concertOrder.getUserId();
		Long businessId = concertOrder.getBusinessId();
		BigDecimal totalAmount = concertOrder.getTotalAmount();
		DiscountTransactionDTO transactionDTO = new DiscountTransactionDTO();
		transactionDTO.setUserId(userId);
		transactionDTO.setDestId(businessId);
		transactionDTO.setContent("演唱會");
		transactionDTO.setRecordId(concertOrder.getId());
		transactionDTO.setFromMoneyType(MoneyTypeEnum.演唱會購票支出.getCode());
		transactionDTO.setFromWalletType(WalletAccountEnum.普通账户.getCode());
		transactionDTO.setDestMoneyType(MoneyTypeEnum.信用卡支付收入.getCode());
		transactionDTO.setDestWalletType(WalletAccountEnum.商家账户.getCode());
		transactionDTO.setAmount(totalAmount);
		transactionDTO.setIsCreditCard(true);
		transactionDTO.setRealMoney(realMoney);
		transactionDTO.setDiscountMoney(discountMoney);
		transactionDTO.setPtDiscountMoney(ptDiscountMoney);
		transactionDTO.setCompanyBearMoney(companyBearMoney);
		transactionDTO.setPtCompanyBearMoney(ptCompanyBearMoney);
		transactionDTO.setUserPayAfterDiscount(userPayAfterDiscount);
		transactionDTO.setCouponId(concertOrder.getCouponId());
		transactionDTO.setOrderType(OrderType.Concert.getCode());
		R transaction = financeClient.discountTransaction(transactionDTO);
		if (!transaction.isSuccess()) {
			throw new ServiceException(transaction.getMsg());
		}

		ImUser user = PGTalkUserCache.getImUser(userId);
		ImMessage msg = msgFactory.concertConsumerNotice(user, realMoney, ptDiscountMoney, PayType.信用卡.getCode(), concertOrder.getId());
		producerManger.sendForwardAndStoreMsg(msg, userId);

		return R.data(new ConcertPayOrderResultVO()
			.setOrderNo(orderNo)
			.setPayment(totalAmount)
			.setRealMoney(realMoney)
			.setPayTime(DateUtils.formatDateTime(concertOrder.getPayTime()))
			.setDiscountMoney(discountMoney)
			.setPtDiscountMoney(ptDiscountMoney)
			.setCouponDiscountMoney(concertOrder.getCouponDiscountMoney()));
	}

	@Override
	@RedisLock(value = "ConcertPayOrderLock:", param = "#userId")
	public Result cancelOrder(Long userId, String orderNo) {
		ConcertOrder concertOrder = getConcertOrder(userId, orderNo);
		if (Func.isEmpty(concertOrder)) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		if (PayStatus.CANCEL.getCode() == concertOrder.getPayStatus()) {
			return Result.createSimpleSuccess(TipConstant.ORDER_HAS_BEEN_PROCESSED);
		}
		if (PayStatus.NO_PAY.getCode() != concertOrder.getPayStatus()) {
			return Result.fail(TipConstant.ORDER_HAS_BEEN_PROCESSED);
		}
		concertOrder.setPayStatus(PayStatus.CANCEL.getCode());
		concertOrder.setUpdateTime(LocalDateTime.now());
		boolean update = this.updateById(concertOrder);
		if (update) {
			return Result.data(concertTicketService.updateConcertTicketStock(concertOrder.getActivityId(), concertOrder.getTicketId(), true));
		}
		return Result.createFail(TipConstant.ERROR);
	}

	@Override
	public PgPage<UserConcertTicketInfoVO> getUserConcertTicketInfoList(Long userId, Integer ticketStatus, PageDTO pageDTO) {
		IPage<UserConcertTicketInfoVO> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		List<UserConcertTicketInfoVO> userConcertTicketInfoList = baseMapper.getUserConcertTicketInfoList(page, userId,ticketStatus);
		if (ticketStatus == 2) {
			return PgPage.of(page.setRecords(userConcertTicketInfoList.stream().peek(item -> {
				if (ConcertTicketType.身心障礙優惠票.getCode() == item.getTicketType()) {
					item.setLastPayTime(item.getAuditTime().plusDays(2));
				} else {
					item.setLastPayTime(item.getCreateTime().plusMinutes(30));
				}
			}).collect(Collectors.toList())));
		}
		return PgPage.of(page.setRecords(userConcertTicketInfoList));
	}

	@Override
	public UserConcertTicketInfoVO getUserConcertTicketInfoDetail(Long userId, String orderNo) {
		UserConcertTicketInfoVO userConcertTicketInfoDetail = baseMapper.getUserConcertTicketInfoDetail(userId, orderNo);
		if (YesNoEnum.是.getCode().equals(userConcertTicketInfoDetail.getIfRefund())) {
			boolean checkIfRefundTicket = concertRefundRuleService.checkIfRefundTicket(userConcertTicketInfoDetail.getActivityId(), userConcertTicketInfoDetail.getActivityDate());
			userConcertTicketInfoDetail.setIfRefund(checkIfRefundTicket ? 1 : 0);
		}
		return userConcertTicketInfoDetail;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Result<Boolean> wicket(Long userId, String orderNo) {
		ConcertOrder concertOrder = this.getById(orderNo);
		if (Func.isEmpty(concertOrder)) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		Long activityId = concertOrder.getActivityId();
		ConcertActivity concertActivity = concertActivityService.getConcertActivity(activityId, IsEnable.enabled.getCode());
		if (Func.isEmpty(concertActivity)) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}
		String wicketUser = concertActivity.getWicketUser();
		String[] split = Func.split(wicketUser, ",");
		if (!ArrayUtils.contains(split, userId.toString())) {
			return Result.createFail(TipConstant.NOT_ALLOW);
		}
		LocalDateTime now = LocalDateTime.now();
		concertOrder.setWicketUserId(userId);
		concertOrder.setUsageTime(now);
		concertOrder.setTicketStatus(TicketStatus.USED.getCode());
		concertOrder.setUpdateTime(now);
		return Result.data(this.updateById(concertOrder));
	}

	@Override
	public Result<UserConcertTicketInfoVO> getWicketTicketDetail(Long userId, String orderNo) {
		UserConcertTicketInfoVO userConcertTicketInfoDetail = baseMapper.getWicketTicketDetail(orderNo);
		if (Func.isEmpty(userConcertTicketInfoDetail)) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		List<Long> wickerUser = Func.toLongList(userConcertTicketInfoDetail.getWicketUser());
		if (!wickerUser.contains(userId)) {
			return Result.createFail(TipConstant.ACTIVITY_COULD_NOT_BE_VERIFIED);
		}
		return Result.data(userConcertTicketInfoDetail);
	}

	@Override
	@RedisLock("HandlingExpiredConcertTicketsLock")
	public void handlingExpiredConcertTickets() {
		LocalDateTime now = LocalDateTime.now();
		String date = now.toLocalDate().format(DateTimeFormatter.ISO_LOCAL_DATE);
		String time = now.toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"));
		List<ConcertOrder> concertExpiredOrderList = baseMapper.getConcertExpiredOrderList(date, time);
		concertExpiredOrderList.parallelStream().forEach(item -> {
			transactionTemplate.execute(new TransactionCallbackWithoutResult() {
				@Override
				protected void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
					item.setTicketStatus(TicketStatus.EXPIRED.getCode());
					item.setUpdateTime(LocalDateTime.now());
					updateById(item);
				}
			});
		});
	}

	@Override
	public ConcertPlaceOrderResultVO getUnpaidOrder(Long userId) {
		UserConcertTicketInfoVO userConcertTicketInfoDetail = baseMapper.getUnpaidOrder(userId);
		if (Func.isEmpty(userConcertTicketInfoDetail)) {
			return new ConcertPlaceOrderResultVO().setOrderNo("");
		}
		return new ConcertPlaceOrderResultVO()
			.setType(userConcertTicketInfoDetail.getType())
			.setOrderNo(userConcertTicketInfoDetail.getOrderNo())
			.setActivityName(userConcertTicketInfoDetail.getActivityName())
			.setTicketName(userConcertTicketInfoDetail.getTicketName())
			.setTicketType(userConcertTicketInfoDetail.getTicketType())
			.setPrice(userConcertTicketInfoDetail.getPrice())
			.setTotalAmount(userConcertTicketInfoDetail.getTotalAmount())
			.setBusinessId(userConcertTicketInfoDetail.getBusinessId())
			.setAccompany(userConcertTicketInfoDetail.getAccompany())
			.setAccompanyPrice(userConcertTicketInfoDetail.getAccompanyPrice())
			.setAccompanyTicketName(userConcertTicketInfoDetail.getAccompanyTicketName())
			;
	}

	@Override
	public UserConcertTicketInfoVO getUserConcertOrderDetail(Long userId, Long activityId) {
		return baseMapper.getUserConcertOrderDetail(userId, activityId);
	}

	@Override
	public boolean updateUserConcertOrderStatus(Long userId, String orderNo, Integer payStatus) {
		return this.lambdaUpdate().eq(ConcertOrder::getUserId, userId).eq(ConcertOrder::getId, orderNo).set(ConcertOrder::getPayStatus, payStatus).update();
	}
}
