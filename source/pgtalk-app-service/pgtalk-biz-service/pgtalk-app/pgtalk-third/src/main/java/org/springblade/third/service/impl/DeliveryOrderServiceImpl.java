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
package org.springblade.third.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dtp.core.thread.DtpExecutor;
import com.google.common.collect.Lists;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.enums.OrderType;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.model.PgPage;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.coupon.enums.CouponStatus;
import org.springblade.coupon.feign.ICouponClient;
import org.springblade.creditcard.feign.ICreditCardApiClient;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.finance.dto.DiscountDealsTransactionDTO;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.mapper.DeliveryOrderMapper;
import org.springblade.im.third.entity.DeliveryConfig;
import org.springblade.im.third.entity.DeliveryOrder;
import org.springblade.im.third.entity.DeliveryTips;
import org.springblade.im.third.enums.LaLaMoveOrderStatus;
import org.springblade.im.third.enums.LaLaMoveResultCode;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.im.third.enums.PayType;
import org.springblade.im.third.vo.DeliveryOrderDetailVO;
import org.springblade.im.third.vo.DeliveryQuotationOrderVO;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.system.cache.ParamCache;
import org.springblade.third.config.LalaMoveConfig;
import org.springblade.third.model.lalamove.dto.LaLaMoveDeliveryOrderDTO;
import org.springblade.third.model.lalamove.dto.LalaMoveOperateDTO;
import org.springblade.third.model.lalamove.dto.LalaMoveOrderDTO;
import org.springblade.third.model.lalamove.dto.LalaMoveQuotationsDTO;
import org.springblade.third.model.lalamove.enums.LaLaMoveStatus;
import org.springblade.third.model.lalamove.vo.Deliveries;
import org.springblade.third.model.lalamove.vo.LaLaMoveOrderStatusNotifyVO;
import org.springblade.third.model.lalamove.vo.LalaMoveDriverVO;
import org.springblade.third.model.lalamove.vo.LalaMoveQuotationVO;
import org.springblade.third.service.IDeliveryConfigService;
import org.springblade.third.service.IDeliveryOrderService;
import org.springblade.third.service.IDeliveryTipsService;
import org.springblade.third.service.LalaMoveApiService;
import org.springblade.third.utils.MessageFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.springblade.core.tool.utils.DateUtil.DATETIME_FORMATTER;

/**
 * 外送订单 服务实现类
 *
 * @author BladeX
 * @since 2021-09-17
 */
@Slf4j
@Service
public class DeliveryOrderServiceImpl extends ServiceImpl<DeliveryOrderMapper, DeliveryOrder> implements IDeliveryOrderService {

	@Autowired
	private LalaMoveApiService lalaMoveApiService;
	@Autowired
	private IAppUserClient appUserClient;
	@Autowired
	private IFinanceClient financeClient;
	@Autowired
	private ICreditCardApiClient creditCardApiClient;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;
	@Autowired
	private IDeliveryTipsService deliveryTipsService;
	@Autowired
	private IDeliveryConfigService deliveryConfigService;
	@Autowired
	private DtpExecutor asyncTaskExecutor;
	@Autowired
	private LalaMoveConfig lalaMoveConfig;
	@Autowired
	private ICouponClient couponClient;

	public static final String CUSTOMER_SERVICE_CANCELED_REMARK = "Canceled by Customer Service";

	private DeliveryOrder getDeliveryOrderByTransactionId(String transactionId) {
		return this.lambdaQuery()
			.eq(DeliveryOrder::getTransactionId, transactionId)
			.one();
	}

	@Override
	public DeliveryOrder getDeliveryOrder(Long userId, String platformOrderNo) {
		return this.lambdaQuery()
			.eq(DeliveryOrder::getUserId, userId)
			.eq(DeliveryOrder::getPlatformOrderNo, platformOrderNo)
			.orderByDesc(DeliveryOrder::getId)
			.last("Limit 1")
			.one();
	}

	@Override
	public DeliveryOrder getDeliveryOrderById(Long userId, Long orderId) {
		return this.lambdaQuery()
			.eq(DeliveryOrder::getUserId, userId)
			.eq(DeliveryOrder::getId, orderId)
			.one();
	}

	private Long buildOrder(Long userId, Long businessId, LaLaMoveDeliveryOrderDTO deliveryOrder, String serviceType, String currency, BigDecimal quotation, BigDecimal serviceCharge, BigDecimal total) {
		Deliveries receipt = deliveryOrder.getDeliveries().get(0);
		DeliveryOrder order = new DeliveryOrder();
		String platformOrderNo = IdWorker.getIdStr();
		order.setPlatformOrderNo(platformOrderNo);
		order.setUserId(userId);
		order.setBusinessId(businessId);
		order.setTips(BigDecimal.ZERO);
		order.setQuotation(quotation);
		order.setPlatformServiceCharge(serviceCharge);
		order.setOrderTotal(total);
		order.setMarket(deliveryOrder.getMarket());
		order.setCurrency(currency);
		order.setServiceType(serviceType);
		order.setServiceTypeId(deliveryOrder.getServiceTypeId());
		order.setSpecialRequests(deliveryOrder.getSpecialRequests());
		order.setContactName(receipt.getName());
		order.setContactPhone(receipt.getPhone());
		order.setAddress(deliveryOrder.getAddress());
		order.setDeliveries(Func.toJson(deliveryOrder.getDeliveries()));
		order.setDeliveryType(deliveryOrder.getDeliveryType());
		order.setScheduleTime(Func.isNotBlank(deliveryOrder.getScheduleTime()) ? LocalDateTime.parse(deliveryOrder.getScheduleTime(), DATETIME_FORMATTER) : null);
		LaLaMoveOrderStatus assigningDriver = LaLaMoveOrderStatus.ASSIGNING_DRIVER;
		order.setOrderStatus(assigningDriver.name());
		order.setOrderStatusDesc(assigningDriver.getDesc());
		order.setPrevOrderStatus("");
		order.setRemark(deliveryOrder.getRemark());
		order.setPayStatus(PayStatus.NO_PAY.getCode());
		order.setPayType(PayType.PGP.getCode());
		LocalDateTime now = LocalDateTime.now();
		order.setCreateTime(now);
		order.setUpdateTime(now);
		this.save(order);
		return order.getId();
	}

	/**
	 * 生成订单获取报价
	 * @param userId
	 * @param deliveryOrder
	 * @return
	 */
	@Override
	public Result<DeliveryQuotationOrderVO> generateOrderQuotation(Long userId, LaLaMoveDeliveryOrderDTO deliveryOrder, boolean isGenerateOrders) {
		Long serviceTypeId = deliveryOrder.getServiceTypeId();
		DeliveryConfig deliveryConfig = deliveryConfigService.getById(serviceTypeId);
		if (Func.isEmpty(deliveryConfig)) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}
		// 查询报价
		Result<LalaMoveQuotationVO> laLaMoveOrder = laLaMoveApi(deliveryOrder, deliveryConfig.getCarModelKey(), true);
		if (!laLaMoveOrder.isSuccess()) {
			return Result.fail(laLaMoveOrder.getCode(), laLaMoveOrder.getMsg());
		}
		LalaMoveQuotationVO laLaMoveOrderData = laLaMoveOrder.getData();
		if (isGenerateOrders) {
			BigDecimal quotedPrice = new BigDecimal(laLaMoveOrderData.getTotalFee());
			BigDecimal serviceCharge = calculationFee(deliveryConfig, quotedPrice);
			BigDecimal total = MoneyFormatUtils.add(quotedPrice, serviceCharge, 0, BigDecimal.ROUND_HALF_UP);
			Long businessId = Func.toLong(ParamCache.getValue(SysConfigEnum.LaLaMove商户号.getCode()), 0L);
			Long orderId = buildOrder(userId, businessId, deliveryOrder, deliveryConfig.getCarModelKey(), laLaMoveOrderData.getTotalFeeCurrency(), quotedPrice, serviceCharge, total);
			return Result.data(new DeliveryQuotationOrderVO()
				.setBusinessId(businessId).setOrderId(orderId).setServiceCharge(MoneyFormatUtils.toString(serviceCharge)).setOrderAmount(MoneyFormatUtils.toString(total)));
		}
		return Result.data(calculateCost(0L, serviceTypeId, laLaMoveOrderData));
	}

	/**
	 * 计算手续费
	 * @param deliveryConfig
	 * @param amount
	 * @return
	 */
	private BigDecimal calculationFee(DeliveryConfig deliveryConfig, BigDecimal amount) {
		BigDecimal handlingFee = deliveryConfig.getHandlingFee();
		if (BigDecimal.ZERO.compareTo(handlingFee) >= 0) {
			return BigDecimal.ZERO;
		}
		if (deliveryConfig.getHandlingFeeType() == 0) {
			return handlingFee;
		}
		if (deliveryConfig.getHandlingFeeType() == 1) {
			BigDecimal scale = MoneyFormatUtils.div(amount, new BigDecimal("100"), MoneyFormatUtils.MONEY4_PRECISION);
			return MoneyFormatUtils.mul(amount, scale, 0);
		}
		return BigDecimal.ZERO;
	}

	/**
	 * 计算手续费
	 * @param serviceTypeId
	 * @param amount
	 * @return
	 */
	private BigDecimal calculationFee(Long serviceTypeId, BigDecimal amount) {
		DeliveryConfig deliveryConfig = deliveryConfigService.getById(serviceTypeId);
		if (Func.isEmpty(deliveryConfig)) {
			return BigDecimal.ZERO;
		}
		return calculationFee(deliveryConfig, amount);
	}


	/**
	 * 支付订单
	 * @param userId
	 * @return
	 */
	@GlobalTransactional
	public Result payOrder(Long userId, LalaMoveOperateDTO dto) {
		String payPwd = dto.getPayPwd();
		if (StringUtils.isBlank(payPwd)) {
			return Result.createFail(TipConstant.PAY_PWD_INCORRECT);
		}
		R validatePayPwd = appUserClient.validatePayPwd(userId, payPwd);
		if (!validatePayPwd.isSuccess()) {
			return Result.getResponse(validatePayPwd.getCode(), Kv.create().set("info", validatePayPwd.getMsg()));
		}
		DeliveryOrder deliveryOrder = getDeliveryOrderById(userId, dto.getOrderId());
		if (Func.isEmpty(deliveryOrder)) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		if (PayStatus.NO_PAY.getCode() != deliveryOrder.getPayStatus()) {
			return Result.createFail(TipConstant.ORDER_HAS_BEEN_PROCESSED);
		}
		Result checkPriceChange = checkPriceChange(deliveryOrder);
		if (!checkPriceChange.isSuccess()) {
			return checkPriceChange;
		}
		BigDecimal total = deliveryOrder.getOrderTotal();
		Long businessId = deliveryOrder.getBusinessId();
		R<DiscountActivityPayBO> calculateDiscountDeduction = financeClient.calculateCouponDiscountDeduction(userId, businessId, total, dto.getUsePt(), OrderType.Delivery.getCode(), dto.getCouponId());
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
		String platformOrderNo = deliveryOrder.getPlatformOrderNo();
		BigDecimal userPayAfterDiscount = discountActivityPayBO.getUserPayAfterDiscount();
		R<Long> singleTransaction = financeClient.singleTransaction(userId, userId, realMoney, "外送服務", platformOrderNo, -1, WalletAccountEnum.普通账户.getCode(), MoneyTypeEnum.外送服務費.getCode());
		if (!singleTransaction.isSuccess()) {
			throw new ServiceException(singleTransaction.getMsg());
		}
		BigDecimal ptDiscountMoney = discountActivityPayBO.getPtDiscountMoney();
		if (ptDiscountMoney.compareTo(BigDecimal.ZERO) > 0) {
			String remark = String.format("訂單金額: %s,商家優惠折扣後金額: %s,PT折扣金額: %s", MoneyFormatUtils.toString(total),MoneyFormatUtils.toString(userPayAfterDiscount),MoneyFormatUtils.toString(ptDiscountMoney));
			R<Long> ptTransaction = financeClient.singleTransaction(userId, businessId, ptDiscountMoney, "外送服務", remark, platformOrderNo, -1, WalletAccountEnum.PT账户.getCode(), MoneyTypeEnum.掃碼付PT數量給商家.getCode());
			if (!ptTransaction.isSuccess()) {
				throw new ServiceException(ptTransaction.getMsg());
			}
		}
		JSONArray array = JSON.parseArray(deliveryOrder.getDeliveries());
		List<Deliveries> deliveries = array.toJavaList(Deliveries.class);
		LaLaMoveDeliveryOrderDTO order = new LaLaMoveDeliveryOrderDTO()
			.setSpecialRequests(deliveryOrder.getSpecialRequests())
			.setCurrency(deliveryOrder.getCurrency())
			.setDeliveryType(deliveryOrder.getDeliveryType())
			.setScheduleTime(Func.isNotEmpty(deliveryOrder.getScheduleTime()) ? DateUtils.formatDateTime(deliveryOrder.getScheduleTime()) : "")
			.setMarket(deliveryOrder.getMarket())
			.setQuotation(deliveryOrder.getQuotation())
			.setDeliveries(deliveries);
		// 下单
		Result<LalaMoveQuotationVO> laLaMoveOrder = laLaMoveApi(order, deliveryOrder.getServiceType(), false);
		if (!laLaMoveOrder.isSuccess()) {
			throw new ServiceException(laLaMoveOrder.getMsg());
		}
		LalaMoveQuotationVO data = laLaMoveOrder.getData();

		log.info("外送服务订单号：{},报价：{}", data.getOrderRef(), data.getTotalFee());

		// 商家实际到账金额 优惠活动后价格减商家承担PT金额
		BigDecimal merchantRealMoney = discountActivityPayBO.getMerchantMoneyAfterDiscount().subtract(discountActivityPayBO.getPtMerchantBearMoney());

		deliveryOrder.setPaymentAmount(realMoney);
		deliveryOrder.setPaymentAmountTotal(realMoney);

		// 優惠券折扣
		deliveryOrder.setCouponId(discountActivityPayBO.getCouponId());
		deliveryOrder.setCouponDiscountMoney(discountActivityPayBO.getCouponDiscountMoney());
		deliveryOrder.setUserPayAfterCouponDiscount(discountActivityPayBO.getUserPayAfterCouponDiscount());
		deliveryOrder.setMerchantMoneyAfterCouponDiscount(discountActivityPayBO.getMerchantMoneyAfterCouponDiscount());

		// 优惠折扣活动
		deliveryOrder.setDiscount(discountActivityPayBO.getDiscountMoney());
		deliveryOrder.setCompanyBearMoney(discountActivityPayBO.getCompanyBearMoney());
		deliveryOrder.setMerchantBearMoney(discountActivityPayBO.getMerchantBearMoney());
		deliveryOrder.setUserPayAfterDiscount(userPayAfterDiscount);
		deliveryOrder.setMerchantMoneyAfterDiscount(discountActivityPayBO.getMerchantMoneyAfterDiscount());

		// PT活动
		deliveryOrder.setPtDiscountMoney(discountActivityPayBO.getPtDiscountMoney());
		deliveryOrder.setPtCompanyBearMoney(discountActivityPayBO.getPtCompanyBearMoney());
		deliveryOrder.setPtMerchantBearMoney(discountActivityPayBO.getPtMerchantBearMoney());
		deliveryOrder.setMerchantRealMoney(merchantRealMoney);

		deliveryOrder.setTransactionId(data.getOrderRef());
		deliveryOrder.setPayType(PayType.PGP.getCode());
		deliveryOrder.setPayStatus(PayStatus.SUCCESS.getCode());
		deliveryOrder.setPayTime(LocalDateTime.now());
		this.updateById(deliveryOrder);

		if (Func.isNotBlank(discountActivityPayBO.getCouponId())) {
			couponClient.updateUserCouponStatus(userId, discountActivityPayBO.getCouponId(), CouponStatus.USED.getCode(), OrderType.Delivery.getCode(), dto.getOrderId().toString());
		}

		ImUser user = PGTalkUserCache.getImUser(userId);
		ImMessage msg =  msgFactory.deliveryConsumeNotice(user, deliveryOrder.getId().toString(), deliveryOrder.getTransactionId(), 0, PayType.PGP.getCode(), realMoney, ptDiscountMoney);
		producerManger.sendForwardAndStoreMsg(msg, userId);

		return Result.createSimpleSuccess(TipConstant.SUCCESS);
	}


	/**
	 * 重置报价
	 * @param deliveryOrder
	 * @param quotationVO
	 */
	private void resetQuote(DeliveryOrder deliveryOrder, LalaMoveQuotationVO quotationVO) {
		DeliveryQuotationOrderVO deliveryQuotationOrderVO = calculateCost(deliveryOrder.getId(), deliveryOrder.getServiceTypeId(), quotationVO);
		deliveryOrder.setQuotation(new BigDecimal(quotationVO.getTotalFee()));
		deliveryOrder.setPlatformServiceCharge(new BigDecimal(deliveryQuotationOrderVO.getServiceCharge()));
		deliveryOrder.setOrderTotal(new BigDecimal(deliveryQuotationOrderVO.getOrderAmount()));

		deliveryOrder.setPaymentAmount(BigDecimal.ZERO);
		deliveryOrder.setPaymentAmountTotal(BigDecimal.ZERO);

		// 优惠折扣活动
		deliveryOrder.setDiscount(BigDecimal.ZERO);
		deliveryOrder.setCompanyBearMoney(BigDecimal.ZERO);
		deliveryOrder.setMerchantBearMoney(BigDecimal.ZERO);
		deliveryOrder.setUserPayAfterDiscount(BigDecimal.ZERO);
		deliveryOrder.setMerchantMoneyAfterDiscount(BigDecimal.ZERO);

		// PT活动
		deliveryOrder.setPtDiscountMoney(BigDecimal.ZERO);
		deliveryOrder.setPtCompanyBearMoney(BigDecimal.ZERO);
		deliveryOrder.setPtMerchantBearMoney(BigDecimal.ZERO);
		deliveryOrder.setMerchantRealMoney(BigDecimal.ZERO);
		this.updateById(deliveryOrder);
	}

	@Override
	public Result<DeliveryQuotationOrderVO> checkPriceChange(DeliveryOrder deliveryOrder) {
		JSONArray array = JSON.parseArray(deliveryOrder.getDeliveries());
		List<Deliveries> deliveries = array.toJavaList(Deliveries.class);
		LaLaMoveDeliveryOrderDTO order = new LaLaMoveDeliveryOrderDTO()
			.setSpecialRequests(deliveryOrder.getSpecialRequests())
			.setCurrency(deliveryOrder.getCurrency())
			.setDeliveryType(deliveryOrder.getDeliveryType())
			.setScheduleTime(Func.isNotEmpty(deliveryOrder.getScheduleTime()) ? DateUtils.formatDateTime(deliveryOrder.getScheduleTime()) : "")
			.setMarket(deliveryOrder.getMarket())
			.setQuotation(deliveryOrder.getQuotation())
			.setDeliveries(deliveries);
		// 查询报价
		Result<LalaMoveQuotationVO> lalaMoveQuotation = laLaMoveApi(order, deliveryOrder.getServiceType(), true);
		if (!lalaMoveQuotation.isSuccess()) {
			return Result.fail(lalaMoveQuotation.getCode(), lalaMoveQuotation.getMsg());
		}
		LalaMoveQuotationVO quotationVO = lalaMoveQuotation.getData();
		if (new BigDecimal(quotationVO.getTotalFee()).compareTo(deliveryOrder.getQuotation()) != 0) {
			DeliveryQuotationOrderVO deliveryQuotationOrderVO = calculateCost(deliveryOrder.getId(), deliveryOrder.getServiceTypeId(), quotationVO);
			deliveryQuotationOrderVO.setBusinessId(deliveryOrder.getBusinessId());
			deliveryOrder.setQuotation(new BigDecimal(quotationVO.getTotalFee()));
			deliveryOrder.setPlatformServiceCharge(new BigDecimal(deliveryQuotationOrderVO.getServiceCharge()));
			deliveryOrder.setOrderTotal(new BigDecimal(deliveryQuotationOrderVO.getOrderAmount()));
			this.updateById(deliveryOrder);
			return Result.data(LaLaMoveResultCode.ERR_PRICE_MISMATCH, deliveryQuotationOrderVO);
		}
		return Result.status(true);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R<DeliveryOrder> deliveryCreditCardPaySuccess(Long userId, String platformOrderNo, String extendData) {
		DeliveryOrder deliveryOrder = this.getDeliveryOrder(userId, platformOrderNo);
		if (Func.isEmpty(deliveryOrder)) {
			return R.fail("外送訂單不存在");
		}
		JSONArray array = JSON.parseArray(deliveryOrder.getDeliveries());
		List<Deliveries> deliveries = array.toJavaList(Deliveries.class);
		LaLaMoveDeliveryOrderDTO order = new LaLaMoveDeliveryOrderDTO()
			.setSpecialRequests(deliveryOrder.getSpecialRequests())
			.setCurrency(deliveryOrder.getCurrency())
			.setDeliveryType(deliveryOrder.getDeliveryType())
			.setScheduleTime(Func.isNotEmpty(deliveryOrder.getScheduleTime()) ? DateUtils.formatDateTime(deliveryOrder.getScheduleTime()) : "")
			.setMarket(deliveryOrder.getMarket())
			.setQuotation(deliveryOrder.getQuotation())
			.setDeliveries(deliveries);

		// 重新获取最新报价
		Result<LalaMoveQuotationVO> quotedPrice = laLaMoveApi(order, deliveryOrder.getServiceType(), true);
		if (quotedPrice.isSuccess()) {
			LalaMoveQuotationVO quotationVO = quotedPrice.getData();
			if (new BigDecimal(quotationVO.getTotalFee()).compareTo(deliveryOrder.getQuotation()) != 0) {
				log.error("订单号:{}, 原报价：{}, 当前报价:{}, 外送服务订单报价变更", deliveryOrder.getPlatformOrderNo(), MoneyFormatUtils.toString(deliveryOrder.getQuotation()), quotationVO.getTotalFee());
				resetQuote(deliveryOrder, quotationVO);
				return R.fail(LaLaMoveResultCode.ERR_PRICE_MISMATCH);
			}
		}

		// 下单
		Result<LalaMoveQuotationVO> laLaMoveOrder = laLaMoveApi(order, deliveryOrder.getServiceType(), false);
		if (!laLaMoveOrder.isSuccess()) {
			log.error("订单号:{}, 外送服务下单失败:{}", deliveryOrder.getPlatformOrderNo(), laLaMoveOrder.getMsg());
			return R.fail(LaLaMoveResultCode.OTHER_ERROR, laLaMoveOrder.getMsg());
		}

		DiscountActivityPayBO discountActivityPayBO = JSON.parseObject(extendData, DiscountActivityPayBO.class);

		BigDecimal realMoney = discountActivityPayBO.getRealMoney();
		BigDecimal userPayAfterDiscount = discountActivityPayBO.getUserPayAfterDiscount();
		// 商家实际到账金额 优惠活动后价格减商家承担PT金额
		BigDecimal merchantRealMoney = discountActivityPayBO.getMerchantMoneyAfterDiscount().subtract(discountActivityPayBO.getPtMerchantBearMoney());

		deliveryOrder.setPaymentAmount(realMoney);
		deliveryOrder.setPaymentAmountTotal(realMoney);

		// 優惠券折扣
		deliveryOrder.setCouponId(discountActivityPayBO.getCouponId());
		deliveryOrder.setCouponDiscountMoney(discountActivityPayBO.getCouponDiscountMoney());
		deliveryOrder.setUserPayAfterCouponDiscount(discountActivityPayBO.getUserPayAfterCouponDiscount());
		deliveryOrder.setMerchantMoneyAfterCouponDiscount(discountActivityPayBO.getMerchantMoneyAfterCouponDiscount());

		// 优惠折扣活动
		deliveryOrder.setDiscount(discountActivityPayBO.getDiscountMoney());
		deliveryOrder.setCompanyBearMoney(discountActivityPayBO.getCompanyBearMoney());
		deliveryOrder.setMerchantBearMoney(discountActivityPayBO.getMerchantBearMoney());
		deliveryOrder.setUserPayAfterDiscount(userPayAfterDiscount);
		deliveryOrder.setMerchantMoneyAfterDiscount(discountActivityPayBO.getMerchantMoneyAfterDiscount());

		// PT活动
		deliveryOrder.setPtDiscountMoney(discountActivityPayBO.getPtDiscountMoney());
		deliveryOrder.setPtCompanyBearMoney(discountActivityPayBO.getPtCompanyBearMoney());
		deliveryOrder.setPtMerchantBearMoney(discountActivityPayBO.getPtMerchantBearMoney());
		deliveryOrder.setMerchantRealMoney(merchantRealMoney);

		// 标记支付成功
		LalaMoveQuotationVO data = laLaMoveOrder.getData();

		LocalDateTime now = LocalDateTime.now();

		deliveryOrder.setTransactionId(data.getOrderRef());
		deliveryOrder.setPayType(PayType.信用卡.getCode());
		deliveryOrder.setPayStatus(PayStatus.SUCCESS.getCode());
		deliveryOrder.setPayTime(now);
		deliveryOrder.setUpdateTime(now);
		this.updateById(deliveryOrder);

		BigDecimal ptDiscountMoney = discountActivityPayBO.getPtDiscountMoney();
		if (ptDiscountMoney.compareTo(BigDecimal.ZERO) > 0) {
			String remark = String.format("訂單金額: %s,商家優惠折扣後金額: %s,PT折扣金額: %s", MoneyFormatUtils.toString(deliveryOrder.getOrderTotal()),MoneyFormatUtils.toString(deliveryOrder.getUserPayAfterDiscount()),MoneyFormatUtils.toString(ptDiscountMoney));
			R<Long> ptTransaction = financeClient.singleTransaction(deliveryOrder.getUserId(), deliveryOrder.getBusinessId(), ptDiscountMoney, "外送服務", remark, deliveryOrder.getPlatformOrderNo(), -1, WalletAccountEnum.PT账户.getCode(), MoneyTypeEnum.掃碼付PT數量給商家.getCode());
			if (!ptTransaction.isSuccess()) {
				throw new ServiceException(ptTransaction.getMsg());
			}
		}

		if (Func.isNotBlank(discountActivityPayBO.getCouponId())) {
			couponClient.updateUserCouponStatus(userId, discountActivityPayBO.getCouponId(), CouponStatus.USED.getCode(), OrderType.Delivery.getCode(), deliveryOrder.getId().toString());
		}

		ImUser user = PGTalkUserCache.getImUser(userId);
		ImMessage msg =  msgFactory.deliveryConsumeNotice(user, deliveryOrder.getId().toString(), deliveryOrder.getTransactionId(), 0, PayType.信用卡.getCode(), deliveryOrder.getPaymentAmount(), ptDiscountMoney);
		producerManger.sendForwardAndStoreMsg(msg, userId);

		return R.data(deliveryOrder);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public R<DeliveryTips> deliveryTipCreditCardPaySuccess(Long userId, String platformOrderNo) {
		DeliveryTips deliveryTips = deliveryTipsService.getById(platformOrderNo);

		DeliveryOrder deliveryOrder = getDeliveryOrder(userId, deliveryTips.getPlatformOrderNo());

		LocalDateTime now = LocalDateTime.now();

		if (!LaLaMoveOrderStatus.ASSIGNING_DRIVER.name().equals(deliveryOrder.getOrderStatus())) {
			log.info("订单号:{}, 订单已變更, 无法添加优先费", deliveryOrder.getPlatformOrderNo());
			deliveryTips.setPayStatus(PayStatus.CANCEL.getCode());
			deliveryTips.setUpdateTime(now);
			deliveryTipsService.updateById(deliveryTips);
			return R.fail(LaLaMoveResultCode.ORDER_STATUS_HAS_CHANGED);
		}

		BigDecimal ptDiscountMoney = deliveryTips.getPtDiscountMoney();
		BigDecimal userPayAfterDiscount = deliveryTips.getUserPayAfterDiscount();
		if (ptDiscountMoney.compareTo(BigDecimal.ZERO) > 0) {
			String remark = String.format("訂單金額: %s,商家優惠折扣後金額: %s,PT折扣金額: %s", MoneyFormatUtils.toString(deliveryOrder.getTips()),MoneyFormatUtils.toString(userPayAfterDiscount),MoneyFormatUtils.toString(ptDiscountMoney));
			R<Long> ptTransaction = financeClient.singleTransaction(userId, deliveryOrder.getBusinessId(), ptDiscountMoney, "外送服務優先費", remark, deliveryOrder.getPlatformOrderNo(), -1, WalletAccountEnum.PT账户.getCode(), MoneyTypeEnum.掃碼付PT數量給商家.getCode());
			if (!ptTransaction.isSuccess()) {
				throw new ServiceException(ptTransaction.getMsg());
			}
		}

		Result addTips = lalaMoveApiService.tips(deliveryOrder.getMarket(), deliveryOrder.getTransactionId(), deliveryTips.getTipsTotal().intValue());
		if (!addTips.isSuccess()) {
			log.error("订单号:{}, 外送服务添加优先费失败:{}", deliveryOrder.getPlatformOrderNo(), addTips.getMsg());
			deliveryTips.setPayStatus(PayStatus.CANCEL.getCode());
			deliveryTips.setUpdateTime(now);
			deliveryTipsService.updateById(deliveryTips);
			return R.fail(LaLaMoveResultCode.OTHER_ERROR, addTips.getMsg());
		}

		// 标记支付成功
		deliveryTips.setPayType(PayType.信用卡.getCode());
		deliveryTips.setPayStatus(PayStatus.SUCCESS.getCode());
		deliveryTips.setPayTime(now);
		deliveryTipsService.updateById(deliveryTips);

		BigDecimal tips = deliveryTips.getTips();
		BigDecimal tipsTotal = deliveryTips.getTipsTotal();

		// 更新订单
		deliveryOrder.setTips(tipsTotal);
		deliveryOrder.setOrderTotal(deliveryOrder.getOrderTotal().add(tips));
		deliveryOrder.setPaymentAmountTotal(deliveryOrder.getPaymentAmountTotal().add(deliveryTips.getPaymentAmount()));
		deliveryOrder.setUpdateTime(now);
		this.updateById(deliveryOrder);

		if (Func.isNotBlank(deliveryTips.getCouponId())) {
			couponClient.updateUserCouponStatus(userId, deliveryTips.getCouponId(), CouponStatus.USED.getCode(), OrderType.DeliveryTips.getCode(), deliveryOrder.getId().toString());
		}

		ImUser user = PGTalkUserCache.getImUser(userId);
		ImMessage msg =  msgFactory.deliveryConsumeNotice(user, deliveryOrder.getId().toString(), deliveryOrder.getTransactionId(), 1, PayType.信用卡.getCode(), deliveryTips.getPaymentAmount(), ptDiscountMoney);
		producerManger.sendForwardAndStoreMsg(msg, userId);

		return R.data(deliveryTips);
	}

	/**
	 * 计算费用
	 * @param orderId
	 * @param serviceTypeId
	 * @param laLaMoveOrderData
	 * @return
	 */
	@Override
	public DeliveryQuotationOrderVO calculateCost(Long orderId, Long serviceTypeId, LalaMoveQuotationVO laLaMoveOrderData) {
		BigDecimal quotedPrice = new BigDecimal(laLaMoveOrderData.getTotalFee());
		BigDecimal serviceCharge = calculationFee(serviceTypeId, quotedPrice);
		BigDecimal total = MoneyFormatUtils.add(quotedPrice, serviceCharge, 0, BigDecimal.ROUND_HALF_UP);
		return new DeliveryQuotationOrderVO()
			.setOrderId(orderId).setServiceCharge(MoneyFormatUtils.toString(serviceCharge)).setOrderAmount(MoneyFormatUtils.toString(total));
	}

	/**
	 * 取消订单
	 * @param userId
	 * @param dto
	 * @return
	 */
	@Override
	@RedisLock(value = "DeliveryServiceLock:", param = "#userId")
	@GlobalTransactional
	public Result cancelOrder(Long userId, LalaMoveOperateDTO dto) {
		DeliveryOrder deliveryOrder = getDeliveryOrderById(userId, dto.getOrderId());
		if (Func.isEmpty(deliveryOrder)) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		if (!(LaLaMoveOrderStatus.ASSIGNING_DRIVER.name().equals(deliveryOrder.getOrderStatus()) || LaLaMoveOrderStatus.ON_GOING.name().equals(deliveryOrder.getOrderStatus()))) {
			return Result.createFail(TipConstant.ERROR);
		}
		if (PayStatus.SUCCESS.getCode() == deliveryOrder.getPayStatus()) {
			// 已支付订单,已下单,需取消外送服务
			Result cancel = lalaMoveApiService.cancel(deliveryOrder.getMarket(), deliveryOrder.getTransactionId());
			if (!cancel.isSuccess()) {
				throw new ServiceException(cancel.getMsg());
			}
		} else {
			// 订单未支付直接取消
			LocalDateTime now = LocalDateTime.now();
			LaLaMoveOrderStatus canceled = LaLaMoveOrderStatus.CANCELED;
			deliveryOrder.setPrevOrderStatus(deliveryOrder.getOrderStatus());
			deliveryOrder.setOrderStatus(canceled.name());
			deliveryOrder.setOrderStatusDesc(canceled.getDesc());
			deliveryOrder.setUpdateTime(now);
			deliveryOrder.setCompleteTime(now);
			deliveryOrder.setPayStatus(PayStatus.CANCEL.getCode());
			this.updateById(deliveryOrder);
		}
		return Result.createSimpleSuccess(TipConstant.CANCEL_SUCCESS);

	}

	/**
	 * 附加小费
	 * @param userId
	 * @param dto
	 * @return
	 */
	@Override
	@GlobalTransactional
	public Result addTips(Long userId, LalaMoveOperateDTO dto) {
		DeliveryOrder deliveryOrder = getDeliveryOrderById(userId, dto.getOrderId());
		if (Func.isEmpty(deliveryOrder)) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		if (PayStatus.SUCCESS.getCode() != deliveryOrder.getPayStatus()) {
			return Result.createFail(TipConstant.NOT_ALLOW);
		}
		if (LaLaMoveOrderStatus.ON_GOING.name().equals(deliveryOrder.getOrderStatus())) {
			return Result.createFail(TipConstant.DRIVER_TAKEN_ORDER_ADD_TIPS_ERROR);
		}
		if (!LaLaMoveOrderStatus.ASSIGNING_DRIVER.name().equals(deliveryOrder.getOrderStatus())) {
			return Result.createFail(TipConstant.ORDER_PAYMENT_FAILED);
		}
		R validatePayPwd = appUserClient.validatePayPwd(userId, dto.getPayPwd());
		if (!validatePayPwd.isSuccess()) {
			return Result.getResponse(validatePayPwd.getCode(), Kv.create().set("info", validatePayPwd.getMsg()));
		}
		Integer amount = dto.getTips();
		Integer minTip = lalaMoveConfig.getMinTip();
		Integer maxTip = lalaMoveConfig.getMaxTip();
		if (!(amount >= minTip && amount <= maxTip)) {
			return Result.createFailI18n(TipConstant.TIP_INSUFFICIENT, minTip, maxTip);
		}
		BigDecimal tips = new BigDecimal(amount.toString());
		if (deliveryOrder.getTips().compareTo(tips) >= 0) {
			return Result.createFail(TipConstant.WRONG_PAYMENT_AMOUNT);
		}
		BigDecimal money = tips.subtract(deliveryOrder.getTips());
		Long businessId = deliveryOrder.getBusinessId();
		R<DiscountActivityPayBO> calculateDiscountDeduction = financeClient.calculateCouponDiscountDeduction(userId, businessId, money, dto.getUsePt(), OrderType.DeliveryTips.getCode(), dto.getCouponId());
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
		R<Long> singleTransaction = financeClient.singleTransaction(userId, userId, realMoney, "外送服務優先費", deliveryOrder.getPlatformOrderNo(), -1, WalletAccountEnum.普通账户.getCode(), MoneyTypeEnum.外送服務優先費.getCode());
		if (!singleTransaction.isSuccess()) {
			throw new ServiceException(singleTransaction.getMsg());
		}
		BigDecimal ptDiscountMoney = discountActivityPayBO.getPtDiscountMoney();
		BigDecimal userPayAfterDiscount = discountActivityPayBO.getUserPayAfterDiscount();
		if (ptDiscountMoney.compareTo(BigDecimal.ZERO) > 0) {
			String remark = String.format("訂單金額: %s,商家優惠折扣後金額: %s,PT折扣金額: %s", MoneyFormatUtils.toString(money),MoneyFormatUtils.toString(userPayAfterDiscount),MoneyFormatUtils.toString(ptDiscountMoney));
			R<Long> ptTransaction = financeClient.singleTransaction(userId, businessId, ptDiscountMoney, "外送服務優先費", remark, deliveryOrder.getPlatformOrderNo(), -1, WalletAccountEnum.PT账户.getCode(), MoneyTypeEnum.掃碼付PT數量給商家.getCode());
			if (!ptTransaction.isSuccess()) {
				throw new ServiceException(ptTransaction.getMsg());
			}
		}
		Result addTips = lalaMoveApiService.tips(deliveryOrder.getMarket(), deliveryOrder.getTransactionId(), amount);
		if (!addTips.isSuccess()) {
			throw new ServiceException(addTips.getMsg());
		}
		LocalDateTime now = LocalDateTime.now();
		deliveryOrder.setTips(tips);
		deliveryOrder.setOrderTotal(deliveryOrder.getOrderTotal().add(money));
		deliveryOrder.setPaymentAmountTotal(deliveryOrder.getPaymentAmountTotal().add(realMoney));
		deliveryOrder.setUpdateTime(now);
		this.updateById(deliveryOrder);

		// 商家实际到账金额 优惠活动后价格减商家承担PT金额
		BigDecimal merchantRealMoney = discountActivityPayBO.getMerchantMoneyAfterDiscount().subtract(discountActivityPayBO.getPtMerchantBearMoney());

		DeliveryTips deliveryTips = new DeliveryTips();
		deliveryTips.setPlatformOrderNo(deliveryOrder.getPlatformOrderNo());
		deliveryTips.setUserId(userId);
		deliveryTips.setTransactionId(deliveryOrder.getTransactionId());
		deliveryTips.setTips(money);
		deliveryTips.setSubTotal(tips.subtract(money));
		deliveryTips.setTipsTotal(tips);
		deliveryTips.setPayType(PayType.PGP.getCode());
		deliveryTips.setPayStatus(PayStatus.SUCCESS.getCode());
		deliveryTips.setAssociateId(singleTransaction.getData().toString());
		deliveryTips.setPayTime(now);
		deliveryTips.setCreateTime(now);
		deliveryTips.setUpdateTime(now);

		deliveryTips.setPaymentAmount(realMoney);

		// 優惠券折扣
		deliveryTips.setCouponId(discountActivityPayBO.getCouponId());
		deliveryTips.setCouponDiscountMoney(discountActivityPayBO.getCouponDiscountMoney());
		deliveryTips.setUserPayAfterCouponDiscount(discountActivityPayBO.getUserPayAfterCouponDiscount());
		deliveryTips.setMerchantMoneyAfterCouponDiscount(discountActivityPayBO.getMerchantMoneyAfterCouponDiscount());

		// 优惠折扣活动
		deliveryTips.setDiscount(discountActivityPayBO.getDiscountMoney());
		deliveryTips.setCompanyBearMoney(discountActivityPayBO.getCompanyBearMoney());
		deliveryTips.setMerchantBearMoney(discountActivityPayBO.getMerchantBearMoney());
		deliveryTips.setUserPayAfterDiscount(userPayAfterDiscount);
		deliveryTips.setMerchantMoneyAfterDiscount(discountActivityPayBO.getMerchantMoneyAfterDiscount());

		// PT活动
		deliveryTips.setPtDiscountMoney(discountActivityPayBO.getPtDiscountMoney());
		deliveryTips.setPtCompanyBearMoney(discountActivityPayBO.getPtCompanyBearMoney());
		deliveryTips.setPtMerchantBearMoney(discountActivityPayBO.getPtMerchantBearMoney());
		deliveryTips.setMerchantRealMoney(merchantRealMoney);

		deliveryTipsService.save(deliveryTips);

		if (Func.isNotBlank(deliveryTips.getCouponId())) {
			couponClient.updateUserCouponStatus(userId, deliveryTips.getCouponId(), CouponStatus.USED.getCode(), OrderType.DeliveryTips.getCode(), deliveryOrder.getId().toString());
		}

		ImUser user = PGTalkUserCache.getImUser(userId);
		ImMessage msg =  msgFactory.deliveryConsumeNotice(user, deliveryOrder.getId().toString(), deliveryOrder.getTransactionId(), 1, PayType.PGP.getCode(), realMoney, ptDiscountMoney);
		producerManger.sendForwardAndStoreMsg(msg, userId);

		return Result.createSimpleSuccess(TipConstant.ADD_SUCCESS);
	}

	@Override
	public Result<LalaMoveQuotationVO> laLaMoveApi(LaLaMoveDeliveryOrderDTO deliveryOrder, String serviceType, boolean isQuotations) {
		List<Deliveries> temps = deliveryOrder.getDeliveries();
		List<LalaMoveQuotationsDTO.Stops> stops = Lists.newArrayList();
		List<LalaMoveQuotationsDTO.Deliveries> deliveriesList = Lists.newArrayList();
		LalaMoveQuotationsDTO.Stops stop = null;
		LalaMoveQuotationsDTO.Deliveries deliveries = null;
		LalaMoveQuotationsDTO.RequesterContact requesterContact = new LalaMoveQuotationsDTO.RequesterContact();
		for (int i = 0, size = temps.size(); i < size; i++) {
			Deliveries deliver = temps.get(i);
			if (i == 0) {
				requesterContact.setName(deliver.getName()).setPhone(deliver.getPhone());
			} else {
				deliveries = new LalaMoveQuotationsDTO.Deliveries().setToStop(i).setRemarks(deliver.getRemarks())
					.setToContact(new LalaMoveQuotationsDTO.Deliveries.ToContact().setName(deliver.getName()).setPhone(deliver.getPhone()));
				deliveriesList.add(deliveries);
			}
			stop = new LalaMoveQuotationsDTO.Stops().setAddresses(new LalaMoveQuotationsDTO.Stops.Addresses().setZh_TW(new LalaMoveQuotationsDTO.Stops.Addresses.ZhTW()
				.setDisplayString(deliver.getPosition() + deliver.getAddress())
				.setMarket(deliveryOrder.getMarket())
			)).setLocation(new LalaMoveQuotationsDTO.Stops.Location().setLat(deliver.getLatitude()).setLng(deliver.getLongitude()));
			stops.add(stop);
		}
		if (isQuotations) {
			LalaMoveQuotationsDTO lalaMoveQuotationsDTO = new LalaMoveQuotationsDTO();
			lalaMoveQuotationsDTO
				.setSpecialRequests(Func.toStrList(deliveryOrder.getSpecialRequests()))
				.setServiceType(serviceType)
				.setScheduleAt(deliveryOrder.getDeliveryType() == 0 ? null : LocalDateTime.parse(deliveryOrder.getScheduleTime(), DATETIME_FORMATTER)
					.atZone(ZoneId.systemDefault()).withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime()
					.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")))
				.setRequesterContact(requesterContact)
				.setDeliveries(deliveriesList)
				.setStops(stops);
			Result<LalaMoveQuotationVO> quotations = lalaMoveApiService.quotations(deliveryOrder.getMarket(), lalaMoveQuotationsDTO);
			if (LaLaMoveResultCode.ERR_OUT_OF_SERVICE_AREA.name().equals(quotations.getMsg())) {
				return Result.fail(LaLaMoveResultCode.ERR_OUT_OF_SERVICE_AREA);
			}
			return quotations;
		}
		LalaMoveOrderDTO lalaMoveOrderDTO = new LalaMoveOrderDTO();
		lalaMoveOrderDTO
			.setQuotedTotalFee(new LalaMoveOrderDTO.QuotedTotalFee().setAmount(MoneyFormatUtils.toString(deliveryOrder.getQuotation())).setCurrency(deliveryOrder.getCurrency()))
			.setSpecialRequests(Func.toStrList(deliveryOrder.getSpecialRequests()))
			.setServiceType(serviceType)
			.setScheduleAt(deliveryOrder.getDeliveryType() == 0 ? null : LocalDateTime.parse(deliveryOrder.getScheduleTime(), DATETIME_FORMATTER)
				.atZone(ZoneId.systemDefault()).withZoneSameInstant(ZoneOffset.UTC).toLocalDateTime()
				.format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")))
			.setRequesterContact(requesterContact)
			.setDeliveries(deliveriesList)
			.setStops(stops);
		return lalaMoveApiService.orders(deliveryOrder.getMarket(), lalaMoveOrderDTO);
	}

	@Override
	@RedisLock(value = "LaLaMoveOrderStatusLock:", param = "#notifyVO.id")
	public Result updateOrderStatus(LaLaMoveOrderStatusNotifyVO notifyVO) {
		LaLaMoveOrderStatus laLaMoveOrderStatus = LaLaMoveOrderStatus.valueOf(notifyVO.getStatus());
		switch (laLaMoveOrderStatus) {
			case ON_GOING:
			case PICKED_UP:
				return processStatusChange(notifyVO, laLaMoveOrderStatus);
			case COMPLETED:
				return processCompletedOrder(notifyVO, laLaMoveOrderStatus);
			case CANCELED:
			case REJECTED:
			case EXPIRED:
				return processStatusChangeAndRefund(notifyVO, laLaMoveOrderStatus);
			case ASSIGNING_DRIVER:
				return processMatchingOrders(notifyVO);
		}
		return Result.status(false);
	}

	/**
	 * 处理匹配中订单
	 * @param notifyVO
	 * @return
	 */
	@Transactional(rollbackFor = Exception.class)
	public Result processMatchingOrders(LaLaMoveOrderStatusNotifyVO notifyVO) {
		DeliveryOrder deliveryOrder = getDeliveryOrderByTransactionId(notifyVO.getId());
		if (Func.isEmpty(deliveryOrder)) {
			log.info("订单号:{}订单不存在,触发订单变更服务===={}", notifyVO.getId(), Func.toJson(notifyVO));
			return Result.success("訂單號不存在,觸發訂單變更");
		}
		if (LaLaMoveOrderStatus.ON_GOING.name().equals(notifyVO.getPreviousStatus())) {
			log.info("用户:{}, 订单号:{}, 由于司机取消订单,重新匹配订单", deliveryOrder.getUserId(), notifyVO.getId());
			deliveryOrder.setDriverId("");
			deliveryOrder.setDriverInfo("");
			deliveryOrder.setShareLink("");
			deliveryOrder.setPrevOrderStatus(notifyVO.getPreviousStatus());
			this.updateById(deliveryOrder);
			return Result.success("司機取消訂單,重新匹配訂單");
		} else {
			log.debug("用户:{}, 订单号:{}, 正在等待司机接单", deliveryOrder.getUserId(), notifyVO.getId());
			return Result.success("等待司機接單");
		}
	}

	/**
	 * 处理状态变更
	 * @param notifyVO
	 * @param laLaMoveOrderStatus
	 */
	@Transactional(rollbackFor = Exception.class)
	public Result processStatusChange(LaLaMoveOrderStatusNotifyVO notifyVO, LaLaMoveOrderStatus laLaMoveOrderStatus) {
		DeliveryOrder deliveryOrder = getDeliveryOrderByTransactionId(notifyVO.getId());
		if (Func.isEmpty(deliveryOrder)) {
			log.error("订单不存在======{}", notifyVO.getId());
			return Result.fail("訂單不存在");
		}
		if (PayStatus.CANCEL.getCode() == deliveryOrder.getPayStatus()) {
			log.error("訂單已取消，狀態變更錯誤======{}", notifyVO.getId());
			return Result.fail("訂單已取消，狀態變更錯誤");
		}
		if (LaLaMoveOrderStatus.ON_GOING == laLaMoveOrderStatus) {
			Result<LalaMoveDriverVO> result = lalaMoveApiService.driverDetail(deliveryOrder.getMarket(), deliveryOrder.getTransactionId(), notifyVO.getDriverId());
			if (result.isSuccess()) {
				deliveryOrder.setDriverInfo(Func.toJson(result.getData()));
			}
		}
		deliveryOrder.setPrevOrderStatus(notifyVO.getPreviousStatus());
		deliveryOrder.setDriverId(notifyVO.getDriverId());
		deliveryOrder.setShareLink(notifyVO.getShareLink());
		deliveryOrder.setOrderStatus(laLaMoveOrderStatus.name());
		deliveryOrder.setOrderStatusDesc(laLaMoveOrderStatus.getDesc());
		deliveryOrder.setUpdateTime(LocalDateTime.now());
		boolean update = this.updateById(deliveryOrder);
		if (update) {
			ImUser user = PGTalkUserCache.getImUser(deliveryOrder.getUserId());
			DeliveryConfig deliveryConfig = deliveryConfigService.getById(deliveryOrder.getServiceTypeId());
			ImMessage msg = msgFactory.laLaMoveOrderStatusNotice(user, laLaMoveOrderStatus, deliveryOrder.getId().toString(), notifyVO.getId(), deliveryConfig.getCarModel());
			producerManger.sendForwardAndStoreMsg(msg, user.getId());
			return Result.success("訂單狀態變更成功");
		}
		return Result.fail("訂單狀態變更失敗");
	}

	/**
	 * 处理完成订单
	 * @param notifyVO
	 * @param laLaMoveOrderStatus
	 */
	@GlobalTransactional
	public Result processCompletedOrder(LaLaMoveOrderStatusNotifyVO notifyVO, LaLaMoveOrderStatus laLaMoveOrderStatus) {
		DeliveryOrder deliveryOrder = getDeliveryOrderByTransactionId(notifyVO.getId());
		if (Func.isEmpty(deliveryOrder)) {
			log.error("订单不存在======{}", notifyVO.getId());
			return Result.fail("訂單不存在");
		}
		if (Func.equals(LaLaMoveOrderStatus.COMPLETED.name(), deliveryOrder.getOrderStatus())) {
			return Result.fail("訂單已完成,重複通知");
		}
		deliveryOrder.setPrevOrderStatus(notifyVO.getPreviousStatus());
		deliveryOrder.setOrderStatus(laLaMoveOrderStatus.name());
		deliveryOrder.setOrderStatusDesc(laLaMoveOrderStatus.getDesc());
		LocalDateTime now = LocalDateTime.now();
		deliveryOrder.setCompleteTime(now);
		deliveryOrder.setUpdateTime(now);
		boolean update = this.updateById(deliveryOrder);
		if (update) {
			DiscountDealsTransactionDTO discountDealsTransactionDTO = buildDiscountDealTransaction(deliveryOrder);
			R deliveryDiscountDealsTransaction = financeClient.deliveryDiscountDealsTransaction(discountDealsTransactionDTO);
			if (!deliveryDiscountDealsTransaction.isSuccess()) {
				throw new ServiceException(deliveryDiscountDealsTransaction.getMsg());
			}
			if (PayType.信用卡.getCode() == deliveryOrder.getPayType()) {
				// 订单完成,开具发票
				asyncTaskExecutor.execute(() -> financeClient.createInvoice(deliveryOrder.getUserId(), deliveryOrder.getId().toString(), OrderType.Delivery.getCode(), deliveryOrder.getPaymentAmountTotal()));
			}
			ImUser user = PGTalkUserCache.getImUser(deliveryOrder.getUserId());
			DeliveryConfig deliveryConfig = deliveryConfigService.getById(deliveryOrder.getServiceTypeId());
			ImMessage msg = msgFactory.laLaMoveOrderStatusNotice(user, laLaMoveOrderStatus, deliveryOrder.getId().toString(), notifyVO.getId(), deliveryConfig.getCarModel());
			producerManger.sendForwardAndStoreMsg(msg, user.getId());
			return Result.success("確認訂單完成");
		}
		return Result.fail("確認訂單失敗");
	}

	private DiscountDealsTransactionDTO buildDiscountDealTransaction(DeliveryOrder deliveryOrder) {
		BigDecimal companyBearMoney = deliveryOrder.getCompanyBearMoney();
		BigDecimal discount = deliveryOrder.getDiscount();
		BigDecimal merchantBearMoney = deliveryOrder.getMerchantBearMoney();
		BigDecimal merchantMoneyAfterDiscount = deliveryOrder.getMerchantMoneyAfterDiscount();
		BigDecimal ptCompanyBearMoney = deliveryOrder.getPtCompanyBearMoney();
		BigDecimal ptDiscountMoney = deliveryOrder.getPtDiscountMoney();
		BigDecimal ptMerchantBearMoney = deliveryOrder.getPtMerchantBearMoney();
		BigDecimal userPayAfterDiscount = deliveryOrder.getUserPayAfterDiscount();
		BigDecimal merchantRealMoney = deliveryOrder.getMerchantRealMoney();
		if (deliveryOrder.getTips().compareTo(BigDecimal.ZERO) > 0) {
			List<DeliveryTips> deliveryTipsRecord = deliveryTipsService.getDeliveryTipsRecord(deliveryOrder.getUserId(), deliveryOrder.getPlatformOrderNo());
			for (DeliveryTips deliveryTips : deliveryTipsRecord) {
				discount = discount.add(deliveryTips.getDiscount());
				companyBearMoney = companyBearMoney.add(deliveryTips.getCompanyBearMoney());
				merchantBearMoney = merchantBearMoney.add(deliveryTips.getMerchantBearMoney());
				merchantMoneyAfterDiscount = merchantMoneyAfterDiscount.add(deliveryTips.getMerchantMoneyAfterDiscount());
				ptCompanyBearMoney = ptCompanyBearMoney.add(deliveryTips.getPtCompanyBearMoney());
				ptDiscountMoney = ptDiscountMoney.add(deliveryTips.getPtDiscountMoney());
				ptMerchantBearMoney = ptMerchantBearMoney.add(deliveryTips.getPtMerchantBearMoney());
				userPayAfterDiscount = userPayAfterDiscount.add(deliveryTips.getUserPayAfterDiscount());
				merchantRealMoney = merchantRealMoney.add(deliveryTips.getMerchantRealMoney());
			}
		}
		DiscountActivityPayBO discountActivityPayBO = new DiscountActivityPayBO()
			.setAmount(deliveryOrder.getOrderTotal())
			.setCompanyBearMoney(companyBearMoney)
			.setDiscountMoney(discount)
			.setMerchantBearMoney(merchantBearMoney)
			.setMerchantMoneyAfterDiscount(merchantMoneyAfterDiscount)
			.setPtCompanyBearMoney(ptCompanyBearMoney)
			.setPtDiscountMoney(ptDiscountMoney)
			.setPtMerchantBearMoney(ptMerchantBearMoney)
			.setRealMoney(deliveryOrder.getPaymentAmountTotal())
			.setUserPayAfterDiscount(userPayAfterDiscount);
		DiscountDealsTransactionDTO discountDealsTransactionDTO = new DiscountDealsTransactionDTO();
		discountDealsTransactionDTO.setUserId(deliveryOrder.getUserId());
		discountDealsTransactionDTO.setBusinessId(deliveryOrder.getBusinessId());
		discountDealsTransactionDTO.setTransactionId(deliveryOrder.getPlatformOrderNo());
		discountDealsTransactionDTO.setMoneyType(MoneyTypeEnum.外送服務費总收入);
		discountDealsTransactionDTO.setDiscountActivityPayBO(discountActivityPayBO);
		return discountDealsTransactionDTO;
	}

	/**
	 * 处理状态变更以及退款
	 * @param notifyVO
	 * @param laLaMoveOrderStatus
	 */
	@GlobalTransactional
	public Result processStatusChangeAndRefund(LaLaMoveOrderStatusNotifyVO notifyVO, LaLaMoveOrderStatus laLaMoveOrderStatus) {
		DeliveryOrder deliveryOrder = getDeliveryOrderByTransactionId(notifyVO.getId());
		if (Func.isEmpty(deliveryOrder)) {
			log.error("狀態變更，订单不存在======{}", notifyVO.getId());
			return Result.fail("訂單不存在");
		}
		LocalDateTime now = LocalDateTime.now();
		if (Func.isNotBlank(notifyVO.getRemark()) && Func.equals(CUSTOMER_SERVICE_CANCELED_REMARK, notifyVO.getRemark())) {
			log.error("LaLaMove取消订单:{}====={}", notifyVO.getId(), notifyVO.getRemark());
			deliveryOrder.setPrevOrderStatus(deliveryOrder.getOrderStatus());
			deliveryOrder.setOrderStatus(LaLaMoveOrderStatus.CUSTOMER_SERVICE_CANCELED.name());
			deliveryOrder.setOrderStatusDesc(notifyVO.getRemark());
			deliveryOrder.setUpdateTime(now);
			this.updateById(deliveryOrder);
			return Result.success("外送系統取消訂單成功");
		}
		if (Func.equals(laLaMoveOrderStatus.name(), deliveryOrder.getOrderStatus())) {
			log.error("訂單取消已處理，重複通知======{}", notifyVO.getId());
			return Result.fail("訂單取消已處理,重複通知");
		}
		if (PayStatus.CANCEL.getCode() == deliveryOrder.getPayStatus()) {
			log.error("訂單取消已退款，重複通知======{}", notifyVO.getId());
			return Result.fail("訂單取消已退款，重複通知");
		}
		// 退款
		refund(deliveryOrder, laLaMoveOrderStatus);
		deliveryOrder.setPrevOrderStatus(notifyVO.getPreviousStatus());
		deliveryOrder.setOrderStatus(laLaMoveOrderStatus.name());
		deliveryOrder.setOrderStatusDesc(laLaMoveOrderStatus.getDesc());
		deliveryOrder.setUpdateTime(now);
		deliveryOrder.setCompleteTime(now);
		deliveryOrder.setPayStatus(PayStatus.CANCEL.getCode());
		boolean update = this.updateById(deliveryOrder);
		if (update) {
			ImUser user = PGTalkUserCache.getImUser(deliveryOrder.getUserId());
			DeliveryConfig deliveryConfig = deliveryConfigService.getById(deliveryOrder.getServiceTypeId());
			ImMessage msg = msgFactory.laLaMoveOrderStatusNotice(user, laLaMoveOrderStatus, deliveryOrder.getId().toString(), notifyVO.getId(), deliveryConfig.getCarModel());
			producerManger.sendForwardAndStoreMsg(msg, user.getId());
			return Result.success("訂單退款成功");
		}
		return Result.fail("訂單退款失敗");
	}

	public void refund(DeliveryOrder deliveryOrder, LaLaMoveOrderStatus laLaMoveOrderStatus) {
		Long userId = deliveryOrder.getUserId();

		// 退资金
		if (PayType.PGP.getCode() == deliveryOrder.getPayType()) {
			BigDecimal money = deliveryOrder.getPaymentAmount();
			R<Long> singleTransaction = financeClient.singleTransaction(userId, userId, money, laLaMoveOrderStatus.getDesc(), deliveryOrder.getPlatformOrderNo(), 1, WalletAccountEnum.普通账户.getCode(), MoneyTypeEnum.外送服務費退回.getCode());
			if (!singleTransaction.isSuccess()) {
				throw new ServiceException(singleTransaction.getMsg());
			}
		} else {
			R sinopacRefund = creditCardApiClient.sinopacRefund(deliveryOrder.getPlatformOrderNo(), OrderType.Delivery.getCode());
			if (!sinopacRefund.isSuccess()) {
				throw new ServiceException(sinopacRefund.getMsg());
			}
		}
		if (Func.isNotBlank(deliveryOrder.getCouponId())) {
			couponClient.updateUserCouponStatus(userId, deliveryOrder.getCouponId(), CouponStatus.USABLE.getCode(), OrderType.Delivery.getCode(), "");
		}

		// 退优先费
		if (deliveryOrder.getTips().compareTo(BigDecimal.ZERO) > 0) {
			List<DeliveryTips> deliveryTipsList = deliveryTipsService.getDeliveryTipsRecord(userId, deliveryOrder.getPlatformOrderNo());
			List<String> list = Lists.newArrayList();
			List<String> couponIds = Lists.newArrayList();
			BigDecimal tips = BigDecimal.ZERO;
			for (DeliveryTips deliveryTips : deliveryTipsList) {
				if (PayType.PGP.getCode() == deliveryTips.getPayType()) {
					tips = tips.add(deliveryTips.getPaymentAmount());
				} else {
					list.add(deliveryTips.getId());
				}
				if (Func.isNotBlank(deliveryTips.getCouponId())) {
					couponIds.add(deliveryTips.getCouponId());
				}
			}
			if (tips.compareTo(BigDecimal.ZERO) > 0) {
				R<Long> singleTransaction = financeClient.singleTransaction(userId, userId, tips, laLaMoveOrderStatus.getDesc(), deliveryOrder.getPlatformOrderNo(), 1, WalletAccountEnum.普通账户.getCode(), MoneyTypeEnum.外送服務優先費退回.getCode());
				if (!singleTransaction.isSuccess()) {
					throw new ServiceException(singleTransaction.getMsg());
				}
			}
			if (list.size() > 0) {
				list.forEach(item -> creditCardApiClient.sinopacRefund(item, OrderType.DeliveryTips.getCode()));
			}
			deliveryTipsService.updateDeliveryTipsRecord(userId, deliveryOrder.getPlatformOrderNo(), PayStatus.CANCEL.getCode());
			if (couponIds.size() > 0) {
				list.forEach(item -> couponClient.updateUserCouponStatus(userId, item, CouponStatus.USABLE.getCode(), OrderType.DeliveryTips.getCode(), ""));
			}
		}
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = "LaLaMoveOrderStatusLock:", param = "#prevTransactionId")
	public Result orderReplace(String currentTransactionId, String prevTransactionId) {
		DeliveryOrder deliveryOrder = getDeliveryOrderByTransactionId(prevTransactionId);
		if (Func.isEmpty(deliveryOrder)) {
			return Result.fail("訂單不存在");
		}
		LocalDateTime now = LocalDateTime.now();
		log.info("原订单号:{}, 新订单号:{}触发订单变更", prevTransactionId, currentTransactionId);
		DeliveryOrder currentDeliveryOrder = new DeliveryOrder();
		BeanUtil.copy(deliveryOrder, currentDeliveryOrder);
		LaLaMoveOrderStatus assigningDriver = LaLaMoveOrderStatus.ASSIGNING_DRIVER;
		currentDeliveryOrder.setDriverId("");
		currentDeliveryOrder.setDriverInfo("");
		currentDeliveryOrder.setShareLink("");
		currentDeliveryOrder.setTransactionId(currentTransactionId);
		currentDeliveryOrder.setPrevTransactionId(prevTransactionId);
		currentDeliveryOrder.setOrderStatus(assigningDriver.name());
		currentDeliveryOrder.setOrderStatusDesc(assigningDriver.getDesc());
		currentDeliveryOrder.setCreateTime(now);
		currentDeliveryOrder.setUpdateTime(now);
		boolean save = this.save(currentDeliveryOrder);
		if (save) {
			// 变更旧订单支付状态
			deliveryOrder.setPayTime(null);
			deliveryOrder.setPayStatus(PayStatus.CANCEL.getCode());
			deliveryOrder.setUpdateTime(now);
			this.updateById(deliveryOrder);
			return Result.success("訂單替換成功");
		}
		return Result.fail("訂單替換失敗");
	}

	@Override
	public Result<PgPage<DeliveryOrderDetailVO>> orderList(Long userId, String address, Integer orderStatus, Integer pageNo) {
		Page page = new Page(pageNo, 20);
		return Result.data(PgPage.of(page.setRecords(baseMapper.getUserDeliveryOrderList(page,Wrappers.<DeliveryOrder>lambdaQuery().eq(DeliveryOrder::getUserId, userId)
			.like(Func.isNotBlank(address), DeliveryOrder::getAddress, address)
			.eq(LaLaMoveStatus.上货中.getCode() == orderStatus, DeliveryOrder::getPayStatus, PayStatus.SUCCESS.getCode())
			.in(LaLaMoveStatus.上货中.getCode() == orderStatus, DeliveryOrder::getOrderStatus, LaLaMoveOrderStatus.ASSIGNING_DRIVER, LaLaMoveOrderStatus.ON_GOING, LaLaMoveOrderStatus.PICKED_UP)
			.in(LaLaMoveStatus.已取消.getCode() == orderStatus, DeliveryOrder::getOrderStatus, LaLaMoveOrderStatus.EXPIRED, LaLaMoveOrderStatus.CANCELED, LaLaMoveOrderStatus.REJECTED)
			.eq(LaLaMoveStatus.已完成.getCode() == orderStatus, DeliveryOrder::getOrderStatus, LaLaMoveOrderStatus.COMPLETED).orderByDesc(DeliveryOrder::getCreateTime)))));
	}

	@Override
	public Result<DeliveryOrderDetailVO> orderDetail(Long userId, Long orderId) {
		return Result.data(baseMapper.getUserDeliveryOrderDetail(Wrappers.<DeliveryOrder>lambdaQuery().eq(DeliveryOrder::getUserId, userId).eq(DeliveryOrder::getId, orderId)));
	}
}
