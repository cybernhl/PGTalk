package org.springblade.creditcard.adapter;


import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.google.common.collect.Maps;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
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
import org.springblade.im.third.entity.UserPayOrders;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.im.third.enums.PayStatusCodeEnum;
import org.springblade.im.third.enums.PayType;
import org.springblade.im.third.enums.TradeState;
import org.springblade.im.third.feign.IThirdPgPayClient;
import org.springblade.im.user.entity.UserCreditCard;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * PG支付信用卡适配器
 *
 * @author Tyd
 * @date 2021/08/16 15:45
 */
@Slf4j
@Service
public class PgPayCreditCardAdapter extends BasicCreditCardAdapter {

	@Autowired
	private IAppUserClient appUserClient;
	@Autowired
	private IThirdPgPayClient thirdPgPayClient;
	@Autowired
	private CreditCardConsumerRecordService creditCardConsumerRecordService;
	@Autowired
	private CreditCardFactory creditCardFactory;
	@Autowired
	private CreditCardConfig creditCardConfig;
	@Autowired
	private ICreditCardConsumerDetailRecordService creditCardConsumerDetailRecordService;
	@Autowired
	private IFinanceClient financeClient;

	@Override
	public OrderType getOrderType() {
		return OrderType.PgPay;
	}

	@Override
	@GlobalTransactional
	public Result creditCardPay(Long loginUserId, CreditCardPayDTO creditCardPayDTO) {
		if (!isEnableCreditCardPay()) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}
		String orderNo = creditCardPayDTO.getOrderNo();
		UserPayOrders userPayOrders = thirdPgPayClient.getPayOrder(creditCardPayDTO.getAppId(), orderNo).getData();
		if (Func.isEmpty(userPayOrders)) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		R<UserCreditCard> getCreditCard = appUserClient.getCreditCard(loginUserId, creditCardPayDTO.getCreditCardId());
		if (!getCreditCard.isSuccess()) {
			return Result.createFail(TipConstant.BANK_CARD_NO_EXIST);
		}
		if (TradeState.CLOSED.name().equals(userPayOrders.getTradeState())) {
			return Result.getResponse(PayStatusCodeEnum.ORDER_CLOSED.getCode(), PayStatusCodeEnum.ORDER_CLOSED.getMessage(), orderNo);
		}
		if (!(TradeState.NOT_PAY.name().equals(userPayOrders.getTradeState()) || TradeState.USER_PAYING.name().equals(userPayOrders.getTradeState()))) {
			return Result.getResponse(PayStatusCodeEnum.ORDER_NOT_EXIST.getCode(), TipConstant.ORDER_DOES_NOT_EXIST, orderNo);
		}
		BigDecimal total = userPayOrders.getTotal();
		R<DiscountActivityPayBO> calculateDiscountDeduction = financeClient.calculateCouponDiscountDeduction(loginUserId, userPayOrders.getBusinessId(), total, creditCardPayDTO.getUsePt(), getOrderType().getCode(), creditCardPayDTO.getCouponId());
		if (!calculateDiscountDeduction.isSuccess()) {
			return Result.createFail(calculateDiscountDeduction.getMsg());
		}
		DiscountActivityPayBO discountActivityPayBO = calculateDiscountDeduction.getData();
		BigDecimal realMoney = discountActivityPayBO.getRealMoney();
		if (realMoney.compareTo(BigDecimal.ZERO) <= 0) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}
		UserCreditCard creditCard = getCreditCard.getData();
		String remark = userPayOrders.getDescription();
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
			creditCardConsumerRecordService.saveCreditCardConsumerRecord(transactionId, userPayOrders.getId(), loginUserId, userPayOrders.getBusinessId(), type, realMoney, orderType, remark,Func.toJson(discountActivityPayBO));
		}
		return result;
	}

	@Override
	Result paySuccess(CreditCardConsumerRecord creditCardConsumerRecord) {
		R<UserPayOrders> payOrderById = thirdPgPayClient.getPayOrderById(creditCardConsumerRecord.getAssociateId());
		if (!payOrderById.isSuccess()) {
			return Result.createFail("訂單不存在");
		}
		UserPayOrders userPayOrders = payOrderById.getData();
		DiscountActivityPayBO discountActivityPayBO = JSON.parseObject(creditCardConsumerRecord.getExtendData(), DiscountActivityPayBO.class);
		BigDecimal userPayAfterDiscount = discountActivityPayBO.getUserPayAfterDiscount();
		// 商家实际到账金额 优惠活动后价格减商家承担PT金额
		BigDecimal merchantRealMoney = discountActivityPayBO.getMerchantMoneyAfterDiscount().subtract(discountActivityPayBO.getPtMerchantBearMoney());
		BigDecimal realMoney = discountActivityPayBO.getRealMoney();

		// 優惠券折扣
		userPayOrders.setCouponId(discountActivityPayBO.getCouponId());
		userPayOrders.setCouponDiscountMoney(discountActivityPayBO.getCouponDiscountMoney());
		userPayOrders.setUserPayAfterCouponDiscount(discountActivityPayBO.getUserPayAfterCouponDiscount());
		userPayOrders.setMerchantMoneyAfterCouponDiscount(discountActivityPayBO.getMerchantMoneyAfterCouponDiscount());
		// 优惠折扣活动
		userPayOrders.setDiscount(discountActivityPayBO.getDiscountMoney());
		userPayOrders.setCompanyBearMoney(discountActivityPayBO.getCompanyBearMoney());
		userPayOrders.setMerchantBearMoney(discountActivityPayBO.getMerchantBearMoney());
		userPayOrders.setUserPayAfterDiscount(userPayAfterDiscount);
		userPayOrders.setMerchantMoneyAfterDiscount(discountActivityPayBO.getMerchantMoneyAfterDiscount());
		// PT活动
		userPayOrders.setPtDiscountMoney(discountActivityPayBO.getPtDiscountMoney());
		userPayOrders.setPtCompanyBearMoney(discountActivityPayBO.getPtCompanyBearMoney());
		userPayOrders.setPtMerchantBearMoney(discountActivityPayBO.getPtMerchantBearMoney());
		// 實際支付金額
		userPayOrders.setMerchantRealMoney(merchantRealMoney);
		userPayOrders.setRealMoney(realMoney);
		userPayOrders.setUserId(creditCardConsumerRecord.getUserId());
		userPayOrders.setPayType(PayType.信用卡.getCode());
		userPayOrders.setUpdateTime(LocalDateTime.now());
		R<Map<String,Object>> creditCardPaySuccess = thirdPgPayClient.pgPaySuccess(userPayOrders);
		if (!creditCardPaySuccess.isSuccess()) {
			throw new ServiceException(creditCardPaySuccess.getMsg());
		}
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
		return Result.data(creditCardPaySuccess.getData());
	}

	@Override
	void payFail(String orderNo, Integer code, String msg) {
		thirdPgPayClient.updatePayOrderStatus(orderNo, code, msg);
	}

	@Override
	public Result queryOrder(CreditCardConsumerRecord creditCardConsumerRecord) {
		R<UserPayOrders> payOrderById = thirdPgPayClient.getPayOrderById(creditCardConsumerRecord.getAssociateId());
		if (!payOrderById.isSuccess()) {
			return Result.createFail("訂單不存在");
		}
		UserPayOrders userPayOrders = payOrderById.getData();
		Map<String, Object> order = Maps.newHashMap();
		order.put("description", userPayOrders.getDescription());
		order.put("orderNo", userPayOrders.getOutTradeNo());
		order.put("payment", MoneyFormatUtils.toString(userPayOrders.getTotal()));
		order.put("discountMoney", MoneyFormatUtils.toString(userPayOrders.getDiscount()));
		order.put("couponDiscountMoney",MoneyFormatUtils.toString(userPayOrders.getCouponDiscountMoney()));
		order.put("ptDiscountMoney", MoneyFormatUtils.toString(userPayOrders.getPtDiscountMoney()));
		order.put("realMoney", MoneyFormatUtils.toString(userPayOrders.getRealMoney()));
		order.put("payTime", DateUtils.formatDateTime(userPayOrders.getPayTime()));
		return Result.data(order);
	}
}
