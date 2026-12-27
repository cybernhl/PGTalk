package org.springblade.creditcard.adapter;


import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.google.common.collect.Maps;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.creditcard.config.CreditCardConfig;
import org.springblade.creditcard.entity.CreditCardConsumerDetailRecord;
import org.springblade.creditcard.entity.CreditCardConsumerRecord;
import org.springblade.common.enums.OrderType;
import org.springblade.creditcard.factory.CreditCardFactory;
import org.springblade.creditcard.model.CreditCardAuthDTO;
import org.springblade.creditcard.model.CreditCardPayDTO;
import org.springblade.creditcard.service.CreditCardConsumerRecordService;
import org.springblade.creditcard.service.ICreditCardConsumerDetailRecordService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.third.entity.DeliveryOrder;
import org.springblade.im.third.entity.DeliveryTips;
import org.springblade.im.third.enums.LaLaMoveOrderStatus;
import org.springblade.im.third.enums.LaLaMoveResultCode;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.im.third.enums.PayType;
import org.springblade.im.third.feign.IDeliveryClient;
import org.springblade.im.user.entity.UserCreditCard;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * 大车队信用卡适配器
 *
 * @author Tyd
 * @date 2021/08/16 15:45
 */
@Slf4j
@Service
public class DeliveryTipsCreditCardAdapter extends BasicCreditCardAdapter {

	@Autowired
	private IAppUserClient appUserClient;
	@Autowired
	private IFinanceClient financeClient;
	@Autowired
	private IDeliveryClient deliveryClient;
	@Autowired
	private CreditCardFactory creditCardFactory;
	@Autowired
	private CreditCardConfig creditCardConfig;
	@Autowired
	private CreditCardConsumerRecordService creditCardConsumerRecordService;
	@Autowired
	private ICreditCardConsumerDetailRecordService creditCardConsumerDetailRecordService;


	@Override
	public OrderType getOrderType() {
		return OrderType.DeliveryTips;
	}

	@Override
	@GlobalTransactional
	public Result creditCardPay(Long loginUserId, CreditCardPayDTO creditCardPayDTO) {
		if (!isEnableCreditCardPay()) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}
		Long orderId = Func.toLong(creditCardPayDTO.getOrderNo());
		DeliveryOrder deliveryOrder = deliveryClient.getDeliveryOrderById(loginUserId, orderId).getData();
		if (Func.isEmpty(deliveryOrder)) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		if (PayStatus.SUCCESS.getCode() != deliveryOrder.getPayStatus()) {
			return Result.createFail(TipConstant.ORDER_PAYMENT_FAILED);
		}
		if (LaLaMoveOrderStatus.ON_GOING.name().equals(deliveryOrder.getOrderStatus())) {
			return Result.createFail(TipConstant.DRIVER_TAKEN_ORDER_ADD_TIPS_ERROR);
		}
		if (!LaLaMoveOrderStatus.ASSIGNING_DRIVER.name().equals(deliveryOrder.getOrderStatus())) {
			return Result.createFail(TipConstant.ORDER_PAYMENT_FAILED);
		}
		BigDecimal tips = creditCardPayDTO.getAmount();
		BigDecimal subtotal = deliveryOrder.getTips();
		if (subtotal.compareTo(tips) >= 0) {
			return Result.createFail(TipConstant.MONEY_INCORRECT);
		}
		R<UserCreditCard> getCreditCard = appUserClient.getCreditCard(loginUserId, creditCardPayDTO.getCreditCardId());
		if (!getCreditCard.isSuccess()) {
			return Result.createFail(TipConstant.BANK_CARD_NO_EXIST);
		}
		BigDecimal money = tips.subtract(subtotal);
		Long businessId = deliveryOrder.getBusinessId();
		R<DiscountActivityPayBO> calculateDiscountDeduction = financeClient.calculateCouponDiscountDeduction(loginUserId, businessId, money, creditCardPayDTO.getUsePt(), getOrderType().getCode(), creditCardPayDTO.getCouponId());
		if (!calculateDiscountDeduction.isSuccess()) {
			return Result.createFail(calculateDiscountDeduction.getMsg());
		}
		DiscountActivityPayBO discountActivityPayBO = calculateDiscountDeduction.getData();
		BigDecimal realMoney = discountActivityPayBO.getRealMoney();
		if (realMoney.compareTo(BigDecimal.ZERO) <= 0) {
			return Result.createFail(TipConstant.MONEY_INCORRECT);
		}
		UserCreditCard creditCard = getCreditCard.getData();
		String remark = "外送服務小費";
		String transactionId = IdWorker.getIdStr();
		int orderType = getOrderType().getCode();
		String type = creditCardConfig.getType();
		CreditCardAuthDTO creditCardAuthDTO = new CreditCardAuthDTO()
			.setTransactionId(transactionId)
			.setOrderType(orderType)
			.setAmount(realMoney)
			.setRemark(remark)
			.setAppType(creditCardPayDTO.getAppType())
			.setCardNo(creditCard.getCardNo())
			.setExpireDate(creditCard.getYear() + creditCard.getMonth())
			.setSecurityCode(creditCard.getSecurityCode());
		Result result;
		if (!isEnableCreditCardPayMock()) {
			result = creditCardFactory.getCreditCardService(type).creditCardAuth(creditCardAuthDTO);
		} else {
			result = creditCardFactory.getCreditCardService(type).creditCardAuthMock(creditCardAuthDTO);
		}
		if (result.isSuccess()) {
			String tipsOrderNo = IdWorker.getIdStr();
			String record = buildCreditCardConsumerRecord(transactionId, tipsOrderNo, loginUserId, 0L, type, realMoney, orderType, remark, Func.toJson(discountActivityPayBO));
			saveDeliveryTip(loginUserId, tipsOrderNo, deliveryOrder.getPlatformOrderNo(), deliveryOrder.getTransactionId(), record, money, subtotal, tips, discountActivityPayBO);
		}
		return result;
	}

	private void saveDeliveryTip(Long userId, String tipsOrderNo, String platformOrderNo, String transactionId, String associateId, BigDecimal money, BigDecimal subTotal, BigDecimal total, DiscountActivityPayBO discountActivityPayBO) {
		DeliveryTips deliveryTips = new DeliveryTips();
		deliveryTips.setId(tipsOrderNo);
		deliveryTips.setUserId(userId);
		deliveryTips.setPlatformOrderNo(platformOrderNo);
		deliveryTips.setTransactionId(transactionId);
		deliveryTips.setAssociateId(associateId);
		deliveryTips.setTips(money);
		deliveryTips.setSubTotal(subTotal);
		deliveryTips.setTipsTotal(total);
		deliveryTips.setPayType(PayType.信用卡.getCode());
		deliveryTips.setPayStatus(PayStatus.NO_PAY.getCode());
		LocalDateTime now = LocalDateTime.now();
		deliveryTips.setCreateTime(now);
		deliveryTips.setUpdateTime(now);

		deliveryTips.setPaymentAmount(discountActivityPayBO.getRealMoney());

		// 優惠券折扣
		deliveryTips.setCouponId(discountActivityPayBO.getCouponId());
		deliveryTips.setCouponDiscountMoney(discountActivityPayBO.getCouponDiscountMoney());
		deliveryTips.setUserPayAfterCouponDiscount(discountActivityPayBO.getUserPayAfterCouponDiscount());
		deliveryTips.setMerchantMoneyAfterCouponDiscount(discountActivityPayBO.getMerchantMoneyAfterCouponDiscount());

		// 优惠折扣活动
		deliveryTips.setDiscount(discountActivityPayBO.getDiscountMoney());
		deliveryTips.setCompanyBearMoney(discountActivityPayBO.getCompanyBearMoney());
		deliveryTips.setMerchantBearMoney(discountActivityPayBO.getMerchantBearMoney());
		deliveryTips.setUserPayAfterDiscount(discountActivityPayBO.getUserPayAfterDiscount());
		deliveryTips.setMerchantMoneyAfterDiscount(discountActivityPayBO.getMerchantMoneyAfterDiscount());

		// PT活动
		deliveryTips.setPtDiscountMoney(discountActivityPayBO.getPtDiscountMoney());
		deliveryTips.setPtCompanyBearMoney(discountActivityPayBO.getPtCompanyBearMoney());
		deliveryTips.setPtMerchantBearMoney(discountActivityPayBO.getPtMerchantBearMoney());

		// 商家实际到账金额 优惠活动后价格减商家承担PT金额
		BigDecimal merchantRealMoney = discountActivityPayBO.getMerchantMoneyAfterDiscount().subtract(discountActivityPayBO.getPtMerchantBearMoney());
		deliveryTips.setMerchantRealMoney(merchantRealMoney);

		deliveryClient.saveDeliveryTipsOrder(deliveryTips);
	}

	private String buildCreditCardConsumerRecord(String transactionId, String associateId, Long userId, Long destId, String creditCardType, BigDecimal amount, Integer orderType, String remark, String extendData) {
		CreditCardConsumerRecord creditCardConsumerRecord = new CreditCardConsumerRecord();
		creditCardConsumerRecord.setOrderNo(transactionId);
		creditCardConsumerRecord.setAssociateId(associateId);
		creditCardConsumerRecord.setOrderType(orderType);
		creditCardConsumerRecord.setUserId(userId);
		creditCardConsumerRecord.setDestId(destId);
		creditCardConsumerRecord.setAmount(amount);
		creditCardConsumerRecord.setTransactionDesc(remark);
		creditCardConsumerRecord.setCreditCardType(creditCardType);
		creditCardConsumerRecord.setPayStatus(PayStatus.NO_PAY.getCode());
		creditCardConsumerRecord.setExtendData(extendData);
		LocalDateTime now = LocalDateTime.now();
		creditCardConsumerRecord.setCreateTime(now);
		creditCardConsumerRecord.setUpdateTime(now);
		creditCardConsumerRecordService.save(creditCardConsumerRecord);
		return creditCardConsumerRecord.getId();
	}

	@Override
	Result paySuccess(CreditCardConsumerRecord creditCardConsumerRecord) {
		R<DeliveryTips> deliveryTipsCreditCardPaySuccess = deliveryClient.deliveryTipsCreditCardPaySuccess(creditCardConsumerRecord.getUserId(), creditCardConsumerRecord.getAssociateId());
		if (LaLaMoveResultCode.ORDER_STATUS_HAS_CHANGED.getCode() == deliveryTipsCreditCardPaySuccess.getCode()) {
			log.info("订单号:{}, 订单已變更, 无法添加优先费执行信用卡退款", creditCardConsumerRecord.getAssociateId());
			return refundForFailedExecution(creditCardConsumerRecord, LaLaMoveResultCode.ORDER_STATUS_HAS_CHANGED.getMessage());
		}

		if (!deliveryTipsCreditCardPaySuccess.isSuccess()) {
			log.error("订单号:{}, 外送服务添加优先费失败:{}, 执行信用卡退款", creditCardConsumerRecord.getAssociateId(), deliveryTipsCreditCardPaySuccess.getMsg());
			return refundForFailedExecution(creditCardConsumerRecord, deliveryTipsCreditCardPaySuccess.getMsg());
		}

		DeliveryTips deliveryTips = deliveryTipsCreditCardPaySuccess.getData();

		LocalDateTime now = LocalDateTime.now();
		creditCardConsumerRecord.setPayStatus(PayStatus.SUCCESS.getCode());
		creditCardConsumerRecord.setUpdateTime(now);
		creditCardConsumerRecordService.updateById(creditCardConsumerRecord);

		// 保存授权记录
		CreditCardConsumerDetailRecord creditCardConsumerDetailRecord = new CreditCardConsumerDetailRecord();
		BeanUtil.copy(creditCardConsumerRecord, creditCardConsumerDetailRecord);
		creditCardConsumerDetailRecord.setCreateTime(now);
		creditCardConsumerDetailRecord.setUpdateTime(now);
		creditCardConsumerDetailRecord.setTradeType(1);
		creditCardConsumerDetailRecord.setAssociateId(creditCardConsumerRecord.getId());
		creditCardConsumerDetailRecordService.save(creditCardConsumerDetailRecord);

		BigDecimal tips = deliveryTips.getTips();

		Map<String, Object> result = Maps.newHashMap();
		result.put("payment", MoneyFormatUtils.toString(tips));
		result.put("discountMoney", MoneyFormatUtils.toString(deliveryTips.getDiscount()));
		result.put("couponDiscountMoney",MoneyFormatUtils.toString(deliveryTips.getCouponDiscountMoney()));
		result.put("ptDiscountMoney", MoneyFormatUtils.toString(deliveryTips.getPtDiscountMoney()));
		result.put("realMoney", MoneyFormatUtils.toString(deliveryTips.getPaymentAmount()));
		result.put("orderNo", deliveryTips.getTransactionId());
		result.put("payTime", DateUtils.formatDateTime(deliveryTips.getPayTime()));
		return Result.data(result);
	}

	@Override
	void payFail(String orderNo, Integer code, String msg) {

	}

	@Override
	public Result queryOrder(CreditCardConsumerRecord creditCardConsumerRecord) {
		R<DeliveryTips> order = deliveryClient.getDeliveryTipsOrder(creditCardConsumerRecord.getAssociateId());
		if (!order.isSuccess()) {
			return Result.createFail("訂單不存在");
		}
		DeliveryTips deliveryTips = order.getData();
		Map<String, Object> result = Maps.newHashMap();
		result.put("payment", MoneyFormatUtils.toString(deliveryTips.getTips()));
		result.put("discountMoney", MoneyFormatUtils.toString(deliveryTips.getDiscount()));
		result.put("couponDiscountMoney",MoneyFormatUtils.toString(deliveryTips.getCouponDiscountMoney()));
		result.put("ptDiscountMoney", MoneyFormatUtils.toString(deliveryTips.getPtDiscountMoney()));
		result.put("realMoney", MoneyFormatUtils.toString(deliveryTips.getPaymentAmount()));
		result.put("orderNo", deliveryTips.getTransactionId());
		result.put("payTime", DateUtils.formatDateTime(deliveryTips.getPayTime()));
		return Result.data(result);
	}
}
