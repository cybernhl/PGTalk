package org.springblade.creditcard.adapter;


import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.creditcard.config.CreditCardConfig;
import org.springblade.creditcard.config.TransferBankConfig;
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
import org.springblade.im.finance.entity.LineRechargeRecord;
import org.springblade.im.finance.enums.LineRechargeStatus;
import org.springblade.im.finance.feign.ILineRechargeRecordClient;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.im.user.dto.UserCreditCardDTO;
import org.springblade.im.user.entity.UserCreditCard;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 购买PGP信用卡适配器
 *
 * @author Tyd
 * @date 2021/08/16 15:45
 */
@Slf4j
@Service
public class BuyPgpCreditCardAdapter extends BasicCreditCardAdapter {

	@Autowired
	private IAppUserClient appUserClient;
	@Autowired
	private ILineRechargeRecordClient lineRechargeRecordService;
	@Autowired
	private CreditCardConsumerRecordService creditCardConsumerRecordService;
	@Autowired
	private CreditCardFactory creditCardFactory;
	@Autowired
	private CreditCardConfig creditCardConfig;
	@Autowired
	private TransferBankConfig transferBankConfig;
	@Autowired
	private ICreditCardConsumerDetailRecordService creditCardConsumerDetailRecordService;

	@Override
	public OrderType getOrderType() {
		return OrderType.BuyPGP;
	}

	@Override
	@GlobalTransactional
	public Result creditCardPay(Long loginUserId, CreditCardPayDTO creditCardPayDTO) {
		if (!isEnableCreditCardPay()) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}
		BigDecimal amount = creditCardPayDTO.getAmount();
		if (amount.compareTo(BigDecimal.ZERO) <= 0) {
			return Result.createFail(TipConstant.MONEY_INCORRECT);
		}
		String cardNo = "", expireDate = "", securityCode = "";
		Long creditCardId = creditCardPayDTO.getCreditCardId();
		if (Func.isNotEmpty(creditCardId) && creditCardId > 0) {
			R<UserCreditCard> getCreditCard = appUserClient.getCreditCard(loginUserId, creditCardId);
			if (!getCreditCard.isSuccess()) {
				return Result.createFail(TipConstant.BANK_CARD_NO_EXIST);
			}
			UserCreditCard creditCard = getCreditCard.getData();
			cardNo = creditCard.getCardNo();
			expireDate = creditCard.getYear() + creditCard.getMonth();
			securityCode = creditCard.getSecurityCode();
		} else {
			UserCreditCardDTO userCreditCard = creditCardPayDTO.getUserCreditCard();
			if (Func.isEmpty(userCreditCard) || StringUtils.isAnyBlank(userCreditCard.getCardNo(), userCreditCard.getYear(), userCreditCard.getMonth(), userCreditCard.getSecurityCode())) {
				return Result.createFail(TipConstant.BANK_CARD_NO_EXIST);
			}
			cardNo = userCreditCard.getCardNo();
			expireDate = userCreditCard.getYear() + userCreditCard.getMonth();
			securityCode = userCreditCard.getSecurityCode();
		}
		if(creditCardPayDTO.getAmount().compareTo(transferBankConfig.getRemittanceMin()) < 0) {
			return Result.createFailI18n(TipConstant.REMITTANCE_MIN, MoneyFormatUtils.toString(transferBankConfig.getRemittanceMin()));
		}
		String remark = "購買PGP";
		String transactionId = IdWorker.getIdStr();
		int orderType = getOrderType().getCode();
		String type = creditCardConfig.getType();
		CreditCardAuthDTO creditCardAuthDTO = new CreditCardAuthDTO()
			.setTransactionId(transactionId)
			.setOrderType(orderType)
			.setAmount(amount)
			.setRemark(remark)
			.setAppType(creditCardPayDTO.getAppType())
			.setCardNo(cardNo)
			.setExpireDate(expireDate)
			.setSecurityCode(securityCode);
		Result result;
		if (!isEnableCreditCardPayMock()) {
			result = creditCardFactory.getCreditCardService(type).creditCardAuth(creditCardAuthDTO);
		} else {
			result = creditCardFactory.getCreditCardService(type).creditCardAuthMock(creditCardAuthDTO);
		}
		if (result.isSuccess()) {
			Long record = buildLineRechargeRecord(loginUserId, amount, transactionId, 0L, cardNo);
			creditCardConsumerRecordService.saveCreditCardConsumerRecord(transactionId, record.toString(), loginUserId, 0L, type, amount, orderType, remark, "");
		}
		return result;
	}

	private Long buildLineRechargeRecord(Long userId, BigDecimal amount, String orderNo, Long bankId, String cardNo) {
		LineRechargeRecord record = new LineRechargeRecord();
		record.setUserId(userId);
		record.setMoney(amount);
		record.setCurrency("TWD");
		record.setAmount(BigDecimal.ZERO);
		record.setGiveAmount(BigDecimal.ZERO);
		record.setTotalAmount(BigDecimal.ZERO);
		record.setGiveNum(BigDecimal.ZERO);
		record.setCreateTime(System.currentTimeMillis());
		record.setUpdateTime(System.currentTimeMillis());
		record.setFlowNo(orderNo);
		record.setStatus(LineRechargeStatus.ING.getCode());
		record.setPayStatus(LineRechargeStatus.ING.getCode());
		record.setRemittanceType("creditCard");
		record.setBankId(bankId);
		record.setRemittanceAccount(cardNo);
		return lineRechargeRecordService.saveLineRechargeRecord(record).getData();
	}


	@Override
	Result paySuccess(CreditCardConsumerRecord creditCardConsumerRecord) {
		R<LineRechargeRecord> lineRechargeByFlowNo = lineRechargeRecordService.getLineRechargeByFlowNo(creditCardConsumerRecord.getTransactionId(), PayStatus.NO_PAY.getCode());
		if (!lineRechargeByFlowNo.isSuccess()) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		LineRechargeRecord lineRechargeRecord = lineRechargeByFlowNo.getData();
		if (lineRechargeRecord.getPayStatus() == 1) {
			return Result.createFail(TipConstant.ORDER_HAS_ARRIVED);
		}
		if (lineRechargeRecord.getStatus() == 1) {
			return Result.createFail(TipConstant.ORDER_HAS_BEEN_PROCESSED);
		}

		// 处理汇款上分
		lineRechargeRecord.setRemittanceTime(DateUtils.formatDateTime(DateUtils.now()));
		lineRechargeRecord.setPayStatus(1);
		lineRechargeRecord.setAmount(creditCardConsumerRecord.getAmount());
		lineRechargeRecord.setCallbackMessage(creditCardConsumerRecord.getCallbackMessage());
		R buyPgpCreditCardPaySuccess = lineRechargeRecordService.buyPgpCreditCardPaySuccess(lineRechargeRecord);
		if (!buyPgpCreditCardPaySuccess.isSuccess()) {
			throw new ServiceException(buyPgpCreditCardPaySuccess.getMsg());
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

		Map<String, Object> resultMap = new HashMap<>();
		resultMap.put("amount", lineRechargeRecord.getAmount());
		resultMap.put("orderNo", lineRechargeRecord.getFlowNo());
		resultMap.put("money", lineRechargeRecord.getMoney());
		return Result.data(resultMap);
	}

	@Override
	void payFail(String orderNo, Integer code, String msg) {
		lineRechargeRecordService.updateLineRechargeRecordStatus(orderNo, code);
	}

	@Override
	public Result queryOrder(CreditCardConsumerRecord creditCardConsumerRecord) {
		R<LineRechargeRecord> lineRechargeByFlowNo = lineRechargeRecordService.getLineRechargeByFlowNo(creditCardConsumerRecord.getOrderNo(), PayStatus.SUCCESS.getCode());
		if (!lineRechargeByFlowNo.isSuccess()) {
			return Result.createFail("訂單正在處理中,請稍後再查看結果");
		}
		LineRechargeRecord lineRechargeRecord = lineRechargeByFlowNo.getData();
		Map<String, Object> resultMap = new HashMap<>();
		resultMap.put("amount", lineRechargeRecord.getAmount());
		resultMap.put("orderNo", lineRechargeRecord.getFlowNo());
		resultMap.put("money", lineRechargeRecord.getMoney());
		return Result.data(resultMap);
	}
}
