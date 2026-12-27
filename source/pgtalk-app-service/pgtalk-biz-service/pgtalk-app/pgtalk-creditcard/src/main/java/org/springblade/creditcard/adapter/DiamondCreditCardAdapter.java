package org.springblade.creditcard.adapter;


import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.dtp.core.thread.DtpExecutor;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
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
import org.springblade.im.finance.entity.DiamondPurchaseProduct;
import org.springblade.im.finance.entity.DiamondPurchaseRecord;
import org.springblade.im.finance.enums.DiamondChangeDesc;
import org.springblade.im.finance.enums.PayModelEnums;
import org.springblade.im.finance.feign.IDiamondClient;
import org.springblade.im.finance.feign.IFinanceClient;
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
 * 购买钻石信用卡适配器
 *
 * @author Tyd
 * @date 2021/08/16 15:45
 */
@Slf4j
@Service
public class DiamondCreditCardAdapter extends BasicCreditCardAdapter {

	@Autowired
	private IAppUserClient appUserClient;
	@Autowired
	private IDiamondClient diamondClient;
	@Autowired
	private IFinanceClient financeClient;
	@Autowired
	private CreditCardConsumerRecordService creditCardConsumerRecordService;
	@Autowired
	private CreditCardFactory creditCardFactory;
	@Autowired
	private CreditCardConfig creditCardConfig;
	@Autowired
	private ICreditCardConsumerDetailRecordService creditCardConsumerDetailRecordService;
	@Autowired
	private DtpExecutor asyncTaskExecutor;

	@Override
	public OrderType getOrderType() {
		return OrderType.Diamond;
	}

	@Override
	@GlobalTransactional
	public Result creditCardPay(Long loginUserId, CreditCardPayDTO creditCardPayDTO) {
		if (!isEnableCreditCardPay()) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}
		R<DiamondPurchaseProduct> diamondPurchaseProduct = diamondClient.getDiamondPurchaseProduct(creditCardPayDTO.getProductId());
		if (!diamondPurchaseProduct.isSuccess()) {
			return Result.createFail(TipConstant.PRODUCT_NOT_EXIT);
		}
		DiamondPurchaseProduct product = diamondPurchaseProduct.getData();
		if (Func.isEmpty(product.getId())) {
			return Result.createFail(TipConstant.PRODUCT_NOT_EXIT);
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
		String remark = "購買鑽石";
		String transactionId = IdWorker.getIdStr();
		int orderType = getOrderType().getCode();
		BigDecimal payPgp = product.getPayPgp();
		String type = creditCardConfig.getType();
		CreditCardAuthDTO creditCardAuthDTO = new CreditCardAuthDTO()
			.setTransactionId(transactionId)
			.setOrderType(orderType)
			.setAmount(payPgp)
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
			Long records = buildDiamondPurchRecord(loginUserId, product, 0L, 0, transactionId, PayModelEnums.信用卡.getValue(), 0);
			creditCardConsumerRecordService.saveCreditCardConsumerRecord(transactionId, records.toString(), loginUserId, 0L, type, payPgp, orderType, remark, "");
		}
		return result;
	}

	public Long buildDiamondPurchRecord(Long loginUserId, DiamondPurchaseProduct product, Long flowId, Integer status, String transactionId,Integer payModel, Integer exchangeType) {
		DiamondPurchaseRecord record = new DiamondPurchaseRecord();
		record.setTransactionId(transactionId);
		record.setUserId(loginUserId);
		record.setCreateTime(LocalDateTime.now());
		record.setUpdateTime(LocalDateTime.now());
		if (PayModelEnums.PGTalk購買.getValue() == product.getPayModel()) {
			if (exchangeType == null || exchangeType == 0) {
				record.setPayPgp(product.getPayPgp());
			} else if (exchangeType == 1) {
				record.setPayPt(product.getPayPgp());
			}
		} else {
			record.setPayPgp(BigDecimal.ZERO);
		}
		record.setPayMoney(product.getPayMoney());
		record.setFlowId(flowId);
		record.setBuyCount(product.getBuyCount());
		record.setSendCount(product.getSendCount());
		record.setPayModel(payModel);
		record.setAppType(product.getAppType());
		record.setProductId(product.getProductId());
		record.setPurchaseOrderNumber("");
		record.setStatus(status);
		record.setDestType(0);
		record.setActivityId(product.getActivityId());
		record.setDescription(DiamondChangeDesc.儲值.name());
		R<Long> saveDiamondPurchaseRecord = diamondClient.saveDiamondPurchaseRecord(record);
		boolean success =  saveDiamondPurchaseRecord.isSuccess();
		if (success) {
			return saveDiamondPurchaseRecord.getData();
		}
		return null;
	}

	@Override
	Result paySuccess(CreditCardConsumerRecord creditCardConsumerRecord) {
		R<DiamondPurchaseRecord> diamondPurchaseRecord = diamondClient.getDiamondPurchaseRecord(creditCardConsumerRecord.getTransactionId());
		if (!diamondPurchaseRecord.isSuccess()) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		DiamondPurchaseRecord record = diamondPurchaseRecord.getData();
		if (Func.isEmpty(record.getId())) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		if (record.getStatus() == 1) {
			return Result.createFail(TipConstant.ORDER_HAS_ARRIVED);
		}
		if (record.getStatus() != 0) {
			return Result.createFail(TipConstant.ORDER_PAYMENT_FAILED);
		}
		R diamondCreditCardPaySuccess = diamondClient.diamondCreditCardPaySuccess(record);
		if (!diamondCreditCardPaySuccess.isSuccess()) {
			throw new ServiceException(diamondCreditCardPaySuccess.getMsg());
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
		asyncTaskExecutor.execute(() -> financeClient.createInvoice(record.getUserId(), record.getId().toString(), OrderType.Diamond.getCode(), record.getPayPgp()));
		Map<String, Object> resultMap = new HashMap<>();
		resultMap.put("amount", record.getBuyCount());
		resultMap.put("sendCount", record.getSendCount());
		resultMap.put("orderNo", record.getTransactionId());
		resultMap.put("money", record.getPayPgp());
		return Result.data(resultMap);
	}

	@Override
	void payFail(String orderNo, Integer code, String msg) {
		diamondClient.updateDiamondPurchaseRecordStatus(orderNo, code);
	}

	@Override
	public Result queryOrder(CreditCardConsumerRecord creditCardConsumerRecord) {
		R<DiamondPurchaseRecord> diamondPurchaseRecord = diamondClient.getDiamondPurchaseRecord(creditCardConsumerRecord.getOrderNo());
		if (!diamondPurchaseRecord.isSuccess()) {
			return Result.createFail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		DiamondPurchaseRecord record = diamondPurchaseRecord.getData();
		Map<String, Object> resultMap = new HashMap<>();
		resultMap.put("amount", record.getBuyCount());
		resultMap.put("sendCount", record.getSendCount());
		resultMap.put("orderNo", record.getTransactionId());
		resultMap.put("money", record.getPayPgp());
		return Result.data(resultMap);
	}
}
