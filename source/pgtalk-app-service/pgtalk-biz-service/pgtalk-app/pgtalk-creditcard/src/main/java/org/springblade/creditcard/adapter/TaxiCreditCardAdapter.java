package org.springblade.creditcard.adapter;


import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.enums.OrderType;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.creditcard.config.CreditCardConfig;
import org.springblade.creditcard.entity.CreditCardConsumerDetailRecord;
import org.springblade.creditcard.entity.CreditCardConsumerRecord;
import org.springblade.creditcard.factory.CreditCardFactory;
import org.springblade.creditcard.model.CreditCardAuthDTO;
import org.springblade.creditcard.model.CreditCardPayDTO;
import org.springblade.creditcard.service.CreditCardConsumerRecordService;
import org.springblade.creditcard.service.ICreditCardConsumerDetailRecordService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.finance.dto.TaxiTransactionRecordDTO;
import org.springblade.im.finance.entity.TaxiTransactionRecord;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.finance.feign.ITaxiTransactionClient;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.UserCreditCard;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

/**
 * 大车队信用卡适配器
 *
 * @author Tyd
 * @date 2021/08/16 15:45
 */
@Slf4j
@Service
public class TaxiCreditCardAdapter extends BasicCreditCardAdapter {

	@Autowired
	private IAppUserClient appUserClient;
	@Autowired
	private ITaxiTransactionClient taxiTransactionRecordService;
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
		return OrderType.Taxi;
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public Result creditCardPay(Long loginUserId, CreditCardPayDTO creditCardPayDTO) {
		if (!isEnableCreditCardPay()) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}
		String orderNo = creditCardPayDTO.getOrderNo();
		TaxiTransactionRecord taxiTransactionRecord = taxiTransactionRecordService.getTaxiTransactionRecord(loginUserId, orderNo).getData();
		if (Objects.isNull(taxiTransactionRecord)) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		R<UserCreditCard> getCreditCard = appUserClient.getCreditCard(loginUserId, creditCardPayDTO.getCreditCardId());
		if (!getCreditCard.isSuccess()) {
			return Result.createFail(TipConstant.BANK_CARD_NO_EXIST);
		}

		if (PayStatus.SUCCESS.getCode() == taxiTransactionRecord.getPayStatus()) {
			return Result.createFail(TipConstant.ORDER_HAS_BEEN_PAID_SUCCESSFULLY);
		}

		if (PayStatus.NO_PAY.getCode() != taxiTransactionRecord.getPayStatus()) {
			return Result.createFail(TipConstant.ORDER_HAS_BEEN_PROCESSED);
		}

		UserCreditCard creditCard = getCreditCard.getData();
		BigDecimal money =  MoneyFormatUtils.moneyFormatToBigDecimal(taxiTransactionRecord.getPayment(), MoneyFormatUtils.DEF_DIV_SCALE, BigDecimal.ROUND_DOWN);   //信用卡金额
		if (BigDecimal.ZERO.compareTo(money) >= 0) {
			return Result.createFail(TipConstant.MONEY_INCORRECT);
		}
		Business business = PGTalkUserCache.getBusiness(taxiTransactionRecord.getBusinessId());
		if (Func.isEmpty(business)) {
			return Result.createFail(TipConstant.NOT_ALLOW);
		}
		//使用PT
		R<DiscountActivityPayBO> calculateDiscountDeduction = financeClient.calculateCouponDiscountDeduction(loginUserId, taxiTransactionRecord.getBusinessId(),money, creditCardPayDTO.getUsePt(), getOrderType().getCode(), creditCardPayDTO.getCouponId());
		if (!calculateDiscountDeduction.isSuccess()) {
			return Result.createFail(TipConstant.ERROR);
		}
		// 用户实际支付金额
		DiscountActivityPayBO discountActivityPayBO = calculateDiscountDeduction.getData();
		BigDecimal realMoney = discountActivityPayBO.getRealMoney();
		if (realMoney.compareTo(BigDecimal.ZERO) <= 0) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}
		String remark = "車資";
		String transactionId = IdWorker.getIdStr();
		int orderType = getOrderType().getCode();
		String type = creditCardConfig.getType();
		CreditCardAuthDTO creditCardAuthDTO = new CreditCardAuthDTO()
			.setTransactionId(transactionId)
			.setOrderType(orderType)
			.setAmount(taxiTransactionRecord.getRealMoney())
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
			creditCardConsumerRecordService.saveCreditCardConsumerRecord(transactionId, taxiTransactionRecord.getId(), loginUserId, taxiTransactionRecord.getBusinessId(), type,
				taxiTransactionRecord.getRealMoney(), orderType, remark,Func.toJson(discountActivityPayBO));
		}
		return result;
	}

	@Override
	Result paySuccess(CreditCardConsumerRecord creditCardConsumerRecord) {
		R<TaxiTransactionRecord> taxiTransactionRecordByOrderId = taxiTransactionRecordService.getTaxiTransactionRecordByOrderId(creditCardConsumerRecord.getAssociateId());
		if (!taxiTransactionRecordByOrderId.isSuccess()) {
			return Result.createFail("訂單不存在");
		}
		TaxiTransactionRecord taxiTransactionRecord = taxiTransactionRecordByOrderId.getData();
		if (PayStatus.SUCCESS.getCode() == taxiTransactionRecord.getPayStatus()) {
			return Result.createFail("訂單已付款,请勿重复操作");
		}
		if (PayStatus.NO_PAY.getCode() != taxiTransactionRecord.getPayStatus()) {
			return Result.createFail("訂單正在處理中,請稍後再查看結果");
		}
		TaxiTransactionRecordDTO taxiTransactionRecordDTO = BeanUtil.copy(taxiTransactionRecord,TaxiTransactionRecordDTO.class);
		taxiTransactionRecordDTO.setExtendData(creditCardConsumerRecord.getExtendData());
		R<Map<String, Object>> creditCardPaySuccess = taxiTransactionRecordService.creditCardPaySuccess(taxiTransactionRecordDTO);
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

	}

	@Override
	public Result queryOrder(CreditCardConsumerRecord creditCardConsumerRecord) {
		R<TaxiTransactionRecord> taxiTransactionRecordByOrderId = taxiTransactionRecordService.getTaxiTransactionRecordByOrderId(creditCardConsumerRecord.getAssociateId());
		if (!taxiTransactionRecordByOrderId.isSuccess()) {
			return Result.createFail("訂單不存在");
		}
		TaxiTransactionRecord taxiTransactionRecord = taxiTransactionRecordByOrderId.getData();
		Map<String, Object> order = Maps.newHashMap();
		order.put("orderNo", taxiTransactionRecord.getTransactionId());
		order.put("payment", MoneyFormatUtils.toString(taxiTransactionRecord.getPayment()));
		order.put("discount", MoneyFormatUtils.toString(taxiTransactionRecord.getDiscount()));
		order.put("realMoney", MoneyFormatUtils.toString(taxiTransactionRecord.getRealMoney()));
		order.put("ptDiscountMoney",MoneyFormatUtils.toString(taxiTransactionRecord.getPtDiscountMoney()));
		order.put("couponDiscountMoney",MoneyFormatUtils.toString(taxiTransactionRecord.getCouponDiscountMoney()));
		order.put("teamNumber", taxiTransactionRecord.getTeamNumber());
		order.put("payTime", taxiTransactionRecord.getPayTime());
		order.put("mission", taxiTransactionRecord.getMission());
		return Result.data(order);
	}
}
