package org.springblade.creditcard.adapter;


import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.enums.IsEnable;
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
import org.springblade.im.activity.dto.CreditCardPaySuccessDTO;
import org.springblade.im.activity.entity.ConcertActivity;
import org.springblade.im.activity.entity.ConcertOrder;
import org.springblade.im.activity.feign.IConcertClient;
import org.springblade.im.activity.vo.ConcertPayOrderResultVO;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.live.enums.AuditStatus;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.im.user.entity.UserCreditCard;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 演唱會信用卡适配器
 *
 * @author Tyd
 * @date 2021/08/16 15:45
 */
@Slf4j
@Service
public class ConcertCreditCardAdapter extends BasicCreditCardAdapter {

	@Autowired
	private IAppUserClient appUserClient;
	@Autowired
	private IConcertClient concertClient;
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
		return OrderType.Concert;
	}

	@Override
	@GlobalTransactional
	public Result creditCardPay(Long loginUserId, CreditCardPayDTO creditCardPayDTO) {
		if (!isEnableCreditCardPay()) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}
		String orderNo = creditCardPayDTO.getOrderNo();
		R<ConcertOrder> getConcertOrder = concertClient.getConcertOrder(loginUserId, orderNo);
		if (!getConcertOrder.isSuccess()) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		ConcertOrder concertOrder = getConcertOrder.getData();
		if (AuditStatus.SUCCESS.getCode() != concertOrder.getAuditStatus()) {
			return Result.fail(TipConstant.REVIEWING_NO_SUBMIT);
		}
		if (PayStatus.NO_PAY.getCode() != concertOrder.getPayStatus()) {
			return Result.fail(TipConstant.ORDER_HAS_BEEN_PROCESSED);
		}
		R<UserCreditCard> getCreditCard = appUserClient.getCreditCard(loginUserId, creditCardPayDTO.getCreditCardId());
		if (!getCreditCard.isSuccess()) {
			return Result.createFail(TipConstant.BANK_CARD_NO_EXIST);
		}
		BigDecimal total = concertOrder.getTotalAmount();
		R<DiscountActivityPayBO> calculateDiscountDeduction = financeClient.calculateCouponDiscountDeduction(loginUserId, concertOrder.getBusinessId(), total, creditCardPayDTO.getUsePt(), OrderType.Concert.getCode(), creditCardPayDTO.getCouponId());
		if (!calculateDiscountDeduction.isSuccess()) {
			return Result.createFail(calculateDiscountDeduction.getMsg());
		}
		DiscountActivityPayBO discountActivityPayBO = calculateDiscountDeduction.getData();
		BigDecimal realMoney = discountActivityPayBO.getRealMoney();
		if (realMoney.compareTo(BigDecimal.ZERO) <= 0) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}
		R<ConcertActivity> getConcertActivity = concertClient.getConcertActivity(concertOrder.getActivityId(), IsEnable.enabled.getCode());
		if (!getConcertActivity.isSuccess()) {
			return Result.createFail(getConcertActivity.getMsg());
		}
		UserCreditCard creditCard = getCreditCard.getData();
		String remark = getConcertActivity.getData().getName();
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
			creditCardConsumerRecordService.saveCreditCardConsumerRecord(transactionId, concertOrder.getId(), loginUserId, concertOrder.getBusinessId(), type, realMoney, orderType, remark,Func.toJson(discountActivityPayBO));
		}
		return result;
	}

	@Override
	Result paySuccess(CreditCardConsumerRecord creditCardConsumerRecord) {
		CreditCardPaySuccessDTO creditCardPaySuccessDTO = new CreditCardPaySuccessDTO();
		creditCardPaySuccessDTO.setUserId(creditCardConsumerRecord.getUserId());
		creditCardPaySuccessDTO.setOrderNo(creditCardConsumerRecord.getAssociateId());
		creditCardPaySuccessDTO.setDiscountInfo(creditCardConsumerRecord.getExtendData());
		R<ConcertPayOrderResultVO> concertCreditCardPaySuccess = concertClient.concertCreditCardPaySuccess(creditCardPaySuccessDTO);
		if (!concertCreditCardPaySuccess.isSuccess()) {
			throw new ServiceException(concertCreditCardPaySuccess.getMsg());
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
		return Result.data(concertCreditCardPaySuccess.getData());
	}

	@Override
	void payFail(String orderNo, Integer code, String msg) {
		concertClient.updateConcertOrderStatus(orderNo, code);
	}

	@Override
	public Result queryOrder(CreditCardConsumerRecord creditCardConsumerRecord) {
		R<ConcertOrder> getConcertOrder = concertClient.getConcertOrder(creditCardConsumerRecord.getUserId(), creditCardConsumerRecord.getAssociateId());
		if (!getConcertOrder.isSuccess()) {
			return Result.createFail("訂單不存在");
		}
		ConcertOrder concertOrder = getConcertOrder.getData();
		return Result.data(new ConcertPayOrderResultVO()
			.setOrderNo(concertOrder.getId())
			.setPayment(concertOrder.getPrice())
			.setRealMoney(concertOrder.getRealMoney())
			.setPayTime(DateUtils.formatDateTime(concertOrder.getPayTime()))
			.setDiscountMoney(concertOrder.getDiscount())
			.setPtDiscountMoney(concertOrder.getPtDiscountMoney())
			.setCouponDiscountMoney(concertOrder.getCouponDiscountMoney()));
	}
}
