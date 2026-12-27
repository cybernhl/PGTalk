package org.springblade.creditcard.adapter;


import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.google.common.collect.Maps;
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
import org.springblade.im.third.enums.LaLaMoveResultCode;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.im.third.feign.IDeliveryClient;
import org.springblade.im.third.vo.DeliveryQuotationOrderVO;
import org.springblade.im.user.entity.UserCreditCard;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
public class DeliveryCreditCardAdapter extends BasicCreditCardAdapter {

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
		return OrderType.Delivery;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Result creditCardPay(Long loginUserId, CreditCardPayDTO creditCardPayDTO) {
		if (!isEnableCreditCardPay()) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}
		Long orderId = Func.toLong(creditCardPayDTO.getOrderNo());
		DeliveryOrder deliveryOrder = deliveryClient.getDeliveryOrderById(loginUserId, orderId).getData();
		if (Func.isEmpty(deliveryOrder)) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		if (PayStatus.NO_PAY.getCode() != deliveryOrder.getPayStatus()) {
			return Result.createFail(TipConstant.ORDER_HAS_BEEN_PROCESSED);
		}
		String platformOrderNo = deliveryOrder.getPlatformOrderNo();
		R<UserCreditCard> getCreditCard = appUserClient.getCreditCard(loginUserId, creditCardPayDTO.getCreditCardId());
		if (!getCreditCard.isSuccess()) {
			return Result.createFail(TipConstant.BANK_CARD_NO_EXIST);
		}
		R<DeliveryQuotationOrderVO> checkPriceChange = deliveryClient.checkPriceChange(deliveryOrder);
		if (!checkPriceChange.isSuccess()) {
			return Result.data(checkPriceChange.getCode(), checkPriceChange.getData(), checkPriceChange.getMsg());
		}
		BigDecimal total = deliveryOrder.getOrderTotal();
		Long businessId = deliveryOrder.getBusinessId();
		R<DiscountActivityPayBO> calculateDiscountDeduction = financeClient.calculateCouponDiscountDeduction(loginUserId, businessId, total, creditCardPayDTO.getUsePt(), getOrderType().getCode(), creditCardPayDTO.getCouponId());
		if (!calculateDiscountDeduction.isSuccess()) {
			return Result.createFail(calculateDiscountDeduction.getMsg());
		}
		DiscountActivityPayBO discountActivityPayBO = calculateDiscountDeduction.getData();
		BigDecimal realMoney = discountActivityPayBO.getRealMoney();
		if (realMoney.compareTo(BigDecimal.ZERO) <= 0) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}
		UserCreditCard creditCard = getCreditCard.getData();
		String remark = "外送服務費";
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
			buildCreditCardConsumerRecord(transactionId, platformOrderNo, loginUserId, 0L, type, realMoney, orderType, remark, Func.toJson(discountActivityPayBO));
		}
		return result;
	}

	public void buildCreditCardConsumerRecord(String transactionId, String associateId, Long userId, Long destId, String creditCardType, BigDecimal amount, Integer orderType, String remark, String extendData) {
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
	}

	@Override
	public Result paySuccess(CreditCardConsumerRecord creditCardConsumerRecord) {
		R<DeliveryOrder> deliveryCreditCardPaySuccess = deliveryClient.deliveryCreditCardPaySuccess(creditCardConsumerRecord.getUserId(), creditCardConsumerRecord.getAssociateId(), creditCardConsumerRecord.getExtendData());
		if (LaLaMoveResultCode.ERR_PRICE_MISMATCH.getCode() == deliveryCreditCardPaySuccess.getCode()) {
			log.error("订单号:{},外送服务订单报价变更, 执行信用卡退款", creditCardConsumerRecord.getAssociateId());
			return refundForFailedExecution(creditCardConsumerRecord, LaLaMoveResultCode.ERR_PRICE_MISMATCH.getMessage());
		}
		if (!deliveryCreditCardPaySuccess.isSuccess()) {
			log.error("订单号:{}, 外送服务下单失败:{}, 执行信用卡退款", creditCardConsumerRecord.getAssociateId(), deliveryCreditCardPaySuccess.getMsg());
			return refundForFailedExecution(creditCardConsumerRecord, deliveryCreditCardPaySuccess.getMsg());
		}

		DeliveryOrder deliveryOrder = deliveryCreditCardPaySuccess.getData();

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

		Map<String, Object> result = Maps.newHashMap();
		result.put("payment", MoneyFormatUtils.toString(deliveryOrder.getOrderTotal()));
		result.put("orderNo", deliveryOrder.getTransactionId());
		result.put("discountMoney", MoneyFormatUtils.toString(deliveryOrder.getDiscount()));
		result.put("couponDiscountMoney",MoneyFormatUtils.toString(deliveryOrder.getCouponDiscountMoney()));
		result.put("ptDiscountMoney", MoneyFormatUtils.toString(deliveryOrder.getPtDiscountMoney()));
		result.put("realMoney", MoneyFormatUtils.toString(deliveryOrder.getPaymentAmountTotal()));
		result.put("payTime", DateUtils.formatDateTime(deliveryOrder.getPayTime()));
		return Result.data(result);
	}

	@Override
	void payFail(String orderNo, Integer code, String msg) {

	}

	@Override
	public Result queryOrder(CreditCardConsumerRecord creditCardConsumerRecord) {
		R<DeliveryOrder> order = deliveryClient.getDeliveryOrder(creditCardConsumerRecord.getUserId(), creditCardConsumerRecord.getAssociateId());
		if (!order.isSuccess()) {
			return Result.createFail("訂單不存在");
		}
		DeliveryOrder deliveryOrder = order.getData();
		Map<String, Object> result = Maps.newHashMap();
		result.put("payment", MoneyFormatUtils.toString(deliveryOrder.getOrderTotal()));
		result.put("discountMoney", MoneyFormatUtils.toString(deliveryOrder.getDiscount()));
		result.put("couponDiscountMoney",MoneyFormatUtils.toString(deliveryOrder.getCouponDiscountMoney()));
		result.put("ptDiscountMoney", MoneyFormatUtils.toString(deliveryOrder.getPtDiscountMoney()));
		result.put("realMoney", MoneyFormatUtils.toString(deliveryOrder.getPaymentAmountTotal()));
		result.put("orderNo", deliveryOrder.getTransactionId());
		result.put("payTime", DateUtils.formatDateTime(deliveryOrder.getPayTime()));
		return Result.data(result);
	}
}
