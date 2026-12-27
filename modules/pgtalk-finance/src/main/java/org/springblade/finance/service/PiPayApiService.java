package org.springblade.finance.service;

import org.springblade.common.utils.Result;
import org.springblade.finance.model.vo.PiPayOrderInfoVO;

public interface PiPayApiService {

	Result generateOrders(String transactionId, String transactionDesc, Integer amount);

	Result<PiPayOrderInfoVO> queryOrder(String orderNo);
}
