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

import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import org.springblade.activity.model.dto.BlessingOrderDTO;
import org.springblade.activity.model.dto.BlessingPayOrderDTO;
import org.springblade.activity.model.dto.ReligiousBlessingInfo;
import org.springblade.activity.model.vo.BlessingOrderResultVO;
import org.springblade.activity.service.IReligiousBlessingConfigService;
import org.springblade.activity.service.IReligiousBlessingOrderService;
import org.springblade.activity.service.IReligiousBlessingRecordService;
import org.springblade.activity.utils.MessageFactory;
import org.springblade.common.enums.OrderType;
import org.springblade.common.enums.YesNoEnum;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.ReligiousBlessingConfig;
import org.springblade.im.activity.entity.ReligiousBlessingOrder;
import org.springblade.im.activity.entity.ReligiousBlessingRecord;
import org.springblade.im.activity.vo.ReligiousPayOrderVO;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.finance.dto.DiscountTransactionDTO;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.mapper.ReligiousBlessingOrderMapper;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.im.third.enums.PayType;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 宗教祈福訂單 服务实现类
 *
 * @author BladeX
 * @since 2022-01-06
 */
@Service
public class ReligiousBlessingOrderServiceImpl extends ServiceImpl<ReligiousBlessingOrderMapper, ReligiousBlessingOrder> implements IReligiousBlessingOrderService {

	@Autowired
	private IReligiousBlessingConfigService religiousBlessingConfigService;
	@Autowired
	private IReligiousBlessingRecordService religiousBlessingRecordService;
	@Autowired
	private IAppUserClient appUserClient;
	@Autowired
	private IFinanceClient financeClient;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;

	@Override
	@Transactional(rollbackFor = Exception.class)
	@RedisLock(value = "ReligiousBlessingOrderLock:", param = "#userId")
	public Result<BlessingOrderResultVO> buildOrder(Long userId, BlessingOrderDTO blessingOrderDTO) {
		ReligiousBlessingConfig religiousBlessingConfig = religiousBlessingConfigService.getReligiousBlessingConfig(blessingOrderDTO.getTempleId());
		if (Func.isEmpty(religiousBlessingConfig)) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}
		return Result.data(generateOrder(userId, religiousBlessingConfig, blessingOrderDTO));
	}

	private BlessingOrderResultVO generateOrder(Long userId, ReligiousBlessingConfig religiousBlessingConfig, BlessingOrderDTO blessingOrderDTO) {
		String orderNo = IdWorker.getIdStr();
		List<ReligiousBlessingInfo> records = blessingOrderDTO.getRecords();
		int quantity = records.size();
		LocalDateTime now = LocalDateTime.now();
		BigDecimal price = religiousBlessingConfig.getPrice();
		BigDecimal totalPrice = MoneyFormatUtils.mul(price, new BigDecimal(Func.toStr(quantity)), 0);
		ReligiousBlessingOrder religiousBlessingOrder = new ReligiousBlessingOrder();
		religiousBlessingOrder.setId(orderNo);
		religiousBlessingOrder.setTempleId(religiousBlessingConfig.getId());
		religiousBlessingOrder.setBusinessId(religiousBlessingConfig.getBusinessId());
		religiousBlessingOrder.setUserId(userId);
		religiousBlessingOrder.setQuantity(quantity);
		religiousBlessingOrder.setPrice(price);
		religiousBlessingOrder.setTotalPrice(totalPrice);
		religiousBlessingOrder.setPayStatus(PayStatus.NO_PAY.getCode());
		religiousBlessingOrder.setPayTime(now);
		religiousBlessingOrder.setCreateTime(now);
		religiousBlessingOrder.setUpdateTime(now);
		boolean save = this.save(religiousBlessingOrder);
		if (save) {
			LocalDate expiredTime = now.with(TemporalAdjusters.lastDayOfYear()).toLocalDate();
			List<ReligiousBlessingRecord> list = records.parallelStream().map(item -> {
				ReligiousBlessingRecord religiousBlessingRecord = new ReligiousBlessingRecord();
				BeanUtil.copy(item, religiousBlessingRecord);
				religiousBlessingRecord.setUserId(userId);
				religiousBlessingRecord.setLightName(religiousBlessingConfig.getLightName());
				religiousBlessingRecord.setTempleId(religiousBlessingConfig.getId());
				religiousBlessingRecord.setOrderNo(orderNo);
				religiousBlessingRecord.setPrice(price);
				religiousBlessingRecord.setPayStatus(PayStatus.NO_PAY.getCode());
				religiousBlessingRecord.setLightUp(YesNoEnum.否.getCode());
				religiousBlessingRecord.setExpiredTime(expiredTime);
				religiousBlessingRecord.setCreateTime(now);
				religiousBlessingRecord.setUpdateTime(now);
				return religiousBlessingRecord;
			}).collect(Collectors.toList());
			religiousBlessingRecordService.saveBatch(list);
		}
		return new BlessingOrderResultVO().setOrderNo(orderNo).setTotalPrice(totalPrice).setBusinessId(religiousBlessingConfig.getBusinessId());
	}

	@Override
	@GlobalTransactional
	public Result<ReligiousPayOrderVO> payOrder(Long userId, BlessingPayOrderDTO blessingPayOrderDTO) {
		R validatePayPwd = appUserClient.validatePayPwd(userId, blessingPayOrderDTO.getPayPwd());
		if (!validatePayPwd.isSuccess()) {
			return Result.getResponse(validatePayPwd.getCode(), Kv.create().set("info", validatePayPwd.getMsg()));
		}
		ReligiousBlessingConfig blessingConfig = religiousBlessingConfigService.getById(blessingPayOrderDTO.getTempleId());
		if (Func.isEmpty(blessingConfig)) {
			return Result.createFail(TipConstant.CONFIGURATION_ERROR);
		}
		ReligiousBlessingOrder blessingOrder = this.getById(blessingPayOrderDTO.getOrderNo());
		if (Func.isEmpty(blessingOrder)) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		if (PayStatus.NO_PAY.getCode() != blessingOrder.getPayStatus()) {
			return Result.fail(TipConstant.ORDER_HAS_BEEN_PROCESSED);
		}
		BigDecimal totalPrice = blessingOrder.getTotalPrice();
		R<DiscountActivityPayBO> calculateDiscountDeduction = financeClient.calculateCouponDiscountDeduction(userId, blessingOrder.getBusinessId(), totalPrice, blessingPayOrderDTO.getUsePt(), OrderType.Blessing.getCode(), blessingPayOrderDTO.getCouponId());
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
		BigDecimal userPayAfterDiscount = discountActivityPayBO.getUserPayAfterDiscount();
		BigDecimal discountMoney = discountActivityPayBO.getDiscountMoney();
		BigDecimal ptDiscountMoney = discountActivityPayBO.getPtDiscountMoney();
		BigDecimal companyBearMoney = discountActivityPayBO.getCompanyBearMoney();
		BigDecimal ptCompanyBearMoney = discountActivityPayBO.getPtCompanyBearMoney();
		// 商家实际到账金额 优惠活动后价格减商家承担PT金额
		BigDecimal merchantRealMoney = discountActivityPayBO.getMerchantMoneyAfterDiscount().subtract(discountActivityPayBO.getPtMerchantBearMoney());
		// 優惠券折扣
		blessingOrder.setCouponId(discountActivityPayBO.getCouponId());
		blessingOrder.setCouponDiscountMoney(discountActivityPayBO.getCouponDiscountMoney());
		blessingOrder.setUserPayAfterCouponDiscount(discountActivityPayBO.getUserPayAfterCouponDiscount());
		blessingOrder.setMerchantMoneyAfterCouponDiscount(discountActivityPayBO.getMerchantMoneyAfterCouponDiscount());
		// 优惠折扣活动
		blessingOrder.setDiscount(discountMoney);
		blessingOrder.setCompanyBearMoney(companyBearMoney);
		blessingOrder.setMerchantBearMoney(discountActivityPayBO.getMerchantBearMoney());
		blessingOrder.setUserPayAfterDiscount(userPayAfterDiscount);
		blessingOrder.setMerchantMoneyAfterDiscount(discountActivityPayBO.getMerchantMoneyAfterDiscount());
		// PT活动
		blessingOrder.setPtDiscountMoney(ptDiscountMoney);
		blessingOrder.setPtCompanyBearMoney(ptCompanyBearMoney);
		blessingOrder.setPtMerchantBearMoney(discountActivityPayBO.getPtMerchantBearMoney());
		// 實際支付金額
		blessingOrder.setMerchantRealMoney(merchantRealMoney);
		blessingOrder.setRealMoney(realMoney);
		// 更新訂單狀態
		blessingOrder.setPayType(PayType.PGP.getCode());
		blessingOrder.setPayStatus(PayStatus.SUCCESS.getCode());
		LocalDateTime now = LocalDateTime.now();
		blessingOrder.setPayTime(now);
		blessingOrder.setUpdateTime(now);
		this.updateById(blessingOrder);
		// 更新祈福記錄狀態
		religiousBlessingRecordService.updateBlessingRecordPayStatus(userId, blessingPayOrderDTO.getOrderNo(), PayStatus.SUCCESS.getCode());
		// 支付
		DiscountTransactionDTO transactionDTO = new DiscountTransactionDTO();
		transactionDTO.setUserId(blessingOrder.getUserId());
		transactionDTO.setDestId(blessingOrder.getBusinessId());
		transactionDTO.setContent(blessingConfig.getLightName());
		transactionDTO.setRecordId(blessingOrder.getId());
		transactionDTO.setFromMoneyType(MoneyTypeEnum.點光明燈支出.getCode());
		transactionDTO.setFromWalletType(WalletAccountEnum.普通账户.getCode());
		transactionDTO.setDestMoneyType(MoneyTypeEnum.點光明燈收入.getCode());
		transactionDTO.setDestWalletType(WalletAccountEnum.商家账户.getCode());
		transactionDTO.setAmount(totalPrice);
		transactionDTO.setIsCreditCard(false);
		transactionDTO.setRealMoney(blessingOrder.getRealMoney());
		transactionDTO.setDiscountMoney(discountMoney);
		transactionDTO.setPtDiscountMoney(ptDiscountMoney);
		transactionDTO.setCompanyBearMoney(companyBearMoney);
		transactionDTO.setPtCompanyBearMoney(ptCompanyBearMoney);
		transactionDTO.setUserPayAfterDiscount(userPayAfterDiscount);
		transactionDTO.setCouponId(blessingOrder.getCouponId());
		transactionDTO.setOrderType(OrderType.Blessing.getCode());
		R transaction = financeClient.discountTransaction(transactionDTO);
		if (!transaction.isSuccess()) {
			throw new ServiceException(transaction.getMsg());
		}
		ImUser user = PGTalkUserCache.getImUser(userId);
		ImMessage msg = msgFactory.religiousBlessingConsumerNotice(user, blessingOrder.getRealMoney(), blessingOrder.getPtDiscountMoney(), PayType.PGP.getCode(), blessingOrder.getId());
		producerManger.sendForwardAndStoreMsg(msg, userId);
		return Result.data(new ReligiousPayOrderVO()
			.setOrderNo(blessingOrder.getId())
			.setTempleId(blessingConfig.getId())
			.setLightUpBackGroundImg(blessingConfig.getLightUpBackGroundImg())
			.setLightUpFinishImg(blessingConfig.getLightUpFinishImg())
			.setReminderDesc(blessingConfig.getReminderDesc())
		);
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public ReligiousPayOrderVO religiousBlessingPaySuccess(ReligiousBlessingOrder blessingOrder) {
		String orderNo = blessingOrder.getId();
		Long userId = blessingOrder.getUserId();
		BigDecimal totalPrice = blessingOrder.getTotalPrice();
		Long templeId = blessingOrder.getTempleId();
		ReligiousBlessingConfig blessingConfig = religiousBlessingConfigService.getById(templeId);
		if (Func.isEmpty(blessingConfig)) {
			throw new ServiceException("祈福配置不存在");
		}
		// 更新訂單狀態
		blessingOrder.setPayType(PayType.信用卡.getCode());
		blessingOrder.setPayStatus(PayStatus.SUCCESS.getCode());
		LocalDateTime now = LocalDateTime.now();
		blessingOrder.setPayTime(now);
		blessingOrder.setUpdateTime(now);
		this.updateById(blessingOrder);
		// 更新祈福記錄狀態
		religiousBlessingRecordService.updateBlessingRecordPayStatus(userId, orderNo, PayStatus.SUCCESS.getCode());

		BigDecimal ptDiscountMoney = blessingOrder.getPtDiscountMoney();
		BigDecimal companyBearMoney = blessingOrder.getCompanyBearMoney();
		BigDecimal ptCompanyBearMoney = blessingOrder.getPtCompanyBearMoney();
		BigDecimal discountMoney = blessingOrder.getDiscount();
		BigDecimal userPayAfterDiscount = blessingOrder.getUserPayAfterDiscount();

		DiscountTransactionDTO transactionDTO = new DiscountTransactionDTO();
		transactionDTO.setUserId(blessingOrder.getUserId());
		transactionDTO.setDestId(blessingOrder.getBusinessId());
		transactionDTO.setContent(blessingConfig.getLightName());
		transactionDTO.setRecordId(orderNo);
		transactionDTO.setFromMoneyType(MoneyTypeEnum.點光明燈支出.getCode());
		transactionDTO.setFromWalletType(WalletAccountEnum.普通账户.getCode());
		transactionDTO.setDestMoneyType(MoneyTypeEnum.信用卡支付收入.getCode());
		transactionDTO.setDestWalletType(WalletAccountEnum.商家账户.getCode());
		transactionDTO.setAmount(totalPrice);
		transactionDTO.setIsCreditCard(true);
		transactionDTO.setRealMoney(blessingOrder.getRealMoney());
		transactionDTO.setDiscountMoney(discountMoney);
		transactionDTO.setPtDiscountMoney(ptDiscountMoney);
		transactionDTO.setCompanyBearMoney(companyBearMoney);
		transactionDTO.setPtCompanyBearMoney(ptCompanyBearMoney);
		transactionDTO.setUserPayAfterDiscount(userPayAfterDiscount);
		transactionDTO.setCouponId(blessingOrder.getCouponId());
		transactionDTO.setOrderType(OrderType.Blessing.getCode());
		R transaction = financeClient.discountTransaction(transactionDTO);
		if (!transaction.isSuccess()) {
			throw new ServiceException(transaction.getMsg());
		}

		ImUser user = PGTalkUserCache.getImUser(userId);
		ImMessage msg = msgFactory.religiousBlessingConsumerNotice(user, blessingOrder.getRealMoney(), ptDiscountMoney, PayType.信用卡.getCode(), orderNo);
		producerManger.sendForwardAndStoreMsg(msg, userId);

		return new ReligiousPayOrderVO()
			.setOrderNo(blessingOrder.getId())
			.setTempleId(blessingConfig.getId())
			.setLightUpBackGroundImg(blessingConfig.getLightUpBackGroundImg())
			.setLightUpFinishImg(blessingConfig.getLightUpFinishImg())
			.setReminderDesc(blessingConfig.getReminderDesc());
	}

	@Override
	public Result cancelOrder(Long userId, BlessingPayOrderDTO blessingPayOrderDTO) {
		ReligiousBlessingOrder blessingOrder = this.getById(blessingPayOrderDTO.getOrderNo());
		if (Func.isEmpty(blessingOrder)) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		if (PayStatus.NO_PAY.getCode() != blessingOrder.getPayStatus()) {
			return Result.fail(TipConstant.ORDER_HAS_BEEN_PROCESSED);
		}
		// 更新訂單狀態
		blessingOrder.setPayStatus(PayStatus.CANCEL.getCode());
		blessingOrder.setUpdateTime(LocalDateTime.now());
		this.updateById(blessingOrder);
		// 更新祈福記錄狀態
		religiousBlessingRecordService.updateBlessingRecordPayStatus(userId, blessingPayOrderDTO.getOrderNo(), PayStatus.CANCEL.getCode());
		return Result.status(true);
	}
}
