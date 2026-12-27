package org.springblade.creditcard.adapter;


import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.enums.OrderType;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.mq.ProducerManger;
import org.springblade.common.mq.entity.ImMessage;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.creditcard.config.CreditCardConfig;
import org.springblade.creditcard.entity.CreditCardConsumerRecord;
import org.springblade.creditcard.factory.CreditCardFactory;
import org.springblade.creditcard.model.CreditCardAuthDTO;
import org.springblade.creditcard.model.CreditCardPayDTO;
import org.springblade.creditcard.service.CreditCardConsumerRecordService;
import org.springblade.creditcard.utils.MessageFactory;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.third.enums.PayStatus;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.dto.UserCreditCardDTO;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * 綁定信用卡适配器
 *
 * @author Tyd
 * @date 2021/08/16 15:45
 */
@Slf4j
@Service
public class BindCreditCardAdapter extends BasicCreditCardAdapter {

	@Autowired
	private IAppUserClient appUserClient;
	@Autowired
	private CreditCardConsumerRecordService creditCardConsumerRecordService;
	@Autowired
	private CreditCardFactory creditCardFactory;
	@Autowired
	private CreditCardConfig creditCardConfig;
	@Autowired
	private MessageFactory msgFactory;
	@Autowired
	private ProducerManger producerManger;

	@Override
	public OrderType getOrderType() {
		return OrderType.Bind;
	}

	@Override
	@GlobalTransactional
	public Result creditCardPay(Long loginUserId, CreditCardPayDTO creditCardPayDTO) {
		if (!isEnableCreditCardPay()) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}
		UserCreditCardDTO userCreditCard = creditCardPayDTO.getUserCreditCard();
		if (Func.isEmpty(userCreditCard)) {
			return Result.createFail(TipConstant.PARAMS_EMPTY);
		}
		R<Boolean> existCreditCard = appUserClient.isExistCreditCard(loginUserId, userCreditCard.getCardNo());
		if (!existCreditCard.isSuccess() || existCreditCard.getData()) {
			return Result.createFail(TipConstant.ACCOUNT_HAS_BEEN_BOUND);
		}
		BigDecimal realMoney = new BigDecimal(Func.toStr(ParamCache.getValue(SysConfigEnum.綁定信用卡支付費用.getCode()), "1"));
		String remark = "信用卡綁定";
		String transactionId = IdWorker.getIdStr();
		int orderType = getOrderType().getCode();
		String type = creditCardConfig.getType();
		CreditCardAuthDTO creditCardAuthDTO = new CreditCardAuthDTO()
			.setTransactionId(transactionId)
			.setOrderType(orderType)
			.setAmount(realMoney)
			.setRemark(remark)
			.setAppType(creditCardPayDTO.getAppType())
			.setCardNo(userCreditCard.getCardNo())
			.setExpireDate(userCreditCard.getYear() + userCreditCard.getMonth())
			.setSecurityCode(userCreditCard.getSecurityCode());
		Result result;
		if (!isEnableCreditCardPayMock()) {
			result = creditCardFactory.getCreditCardService(type).creditCardAuth(creditCardAuthDTO);
		} else {
			result = creditCardFactory.getCreditCardService(type).creditCardAuthMock(creditCardAuthDTO);
		}
		if (result.isSuccess()) {
			creditCardConsumerRecordService.saveCreditCardConsumerRecord(transactionId, null, loginUserId, 0L, type, realMoney, orderType, remark, Func.toJson(userCreditCard));
		}
		return result;
	}

	@Override
	Result paySuccess(CreditCardConsumerRecord creditCardConsumerRecord) {
		UserCreditCardDTO userCreditCard = JSON.parseObject(creditCardConsumerRecord.getExtendData(), UserCreditCardDTO.class);
		Long userId = creditCardConsumerRecord.getUserId();
		R<Map<String, Object>> saveUserCreditCard = appUserClient.saveUserCreditCard(userId, userCreditCard);
		if (!saveUserCreditCard.isSuccess()) {
			throw new ServiceException(saveUserCreditCard.getMsg());
		}
		ImUser user = PGTalkUserCache.getImUser(userId);
		// 通知用户消費成功
		ImMessage message = msgFactory.creditCardConsumerNotice(userId, userId, user.getNickName(), user.getHeadUrl(), 1, "0", creditCardConsumerRecord.getAmount(), BigDecimal.ZERO);
		producerManger.sendForwardAndStoreMsg(message, userId);
		refundForFailedExecution(creditCardConsumerRecord, "綁定信用卡成功刷退");
		message = msgFactory.creditCardRefundNotice(user, userId, 0, creditCardConsumerRecord.getAmount());
		producerManger.sendForwardAndStoreMsg(message, userId);
		Map<String, Object> data = saveUserCreditCard.getData();
		data.put("money", creditCardConsumerRecord.getAmount());
		data.put("payTime", DateUtils.formatDateTime(creditCardConsumerRecord.getPayTime()));
		return Result.data(data);
	}

	@Override
	void payFail(String orderNo, Integer code, String msg) {
	}

	@Override
	public Result queryOrder(CreditCardConsumerRecord creditCardConsumerRecord) {
		if (PayStatus.SUCCESS.getCode() == creditCardConsumerRecord.getPayStatus()) {
			UserCreditCardDTO userCreditCard = JSON.parseObject(creditCardConsumerRecord.getExtendData(), UserCreditCardDTO.class);
			Map<String, Object> data = Func.toMap(userCreditCard);
			data.put("money", creditCardConsumerRecord.getAmount());
			return Result.data(data);
		} else {
			return Result.data(502, creditCardConsumerRecord.getOrderNo(), creditCardConsumerRecord.getPayStatusDesc());
		}
	}
}
