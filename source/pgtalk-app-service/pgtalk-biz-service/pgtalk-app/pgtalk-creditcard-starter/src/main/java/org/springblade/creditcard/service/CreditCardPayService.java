package org.springblade.creditcard.service;

import org.springblade.common.utils.Result;
import org.springblade.common.enums.OrderType;
import org.springblade.creditcard.entity.CreditCardConsumerRecord;
import org.springblade.creditcard.model.CreditCardCallbackVO;
import org.springblade.creditcard.model.CreditCardPayDTO;

public interface CreditCardPayService {

	OrderType getOrderType();

	Result creditCardPay(Long loginUserId, CreditCardPayDTO creditCardPayDTO);

	Result callback(String type, Result<CreditCardCallbackVO> callback);

	Result queryOrder(CreditCardConsumerRecord creditCardConsumerRecord);
}
