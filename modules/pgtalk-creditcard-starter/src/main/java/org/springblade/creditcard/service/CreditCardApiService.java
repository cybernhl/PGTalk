package org.springblade.creditcard.service;

import org.springblade.common.utils.Result;
import org.springblade.creditcard.enums.CreditCardType;
import org.springblade.creditcard.model.CreditCardAuthDTO;
import org.springblade.creditcard.model.CreditCardCallbackVO;

import java.util.Map;

public interface CreditCardApiService {

	/**
	 * 实例所支持的状态类型
	 * @return
	 */
	CreditCardType getType();

	Result creditCardAuth(CreditCardAuthDTO cardAuthDTO);

	Result refund(CreditCardAuthDTO dto);

	Result queryOrder(CreditCardAuthDTO dto);

	Result<CreditCardCallbackVO> callback(Map<String, String> params);

	Result<CreditCardCallbackVO> activeRequestStatus(String orderNo);

	Result creditCardAuthMock(CreditCardAuthDTO cardAuthDTO);
}
