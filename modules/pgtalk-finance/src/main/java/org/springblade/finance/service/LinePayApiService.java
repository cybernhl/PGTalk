package org.springblade.finance.service;

import org.springblade.common.utils.Result;
import org.springblade.finance.model.dto.LinePaymentRequestDTO;
import org.springblade.finance.model.vo.LinePayResponseVO;
import org.springblade.im.finance.entity.LineRechargeRecord;

import java.math.BigDecimal;

public interface LinePayApiService {

	/**
	 * 校验支付状态
	 * @param transactionId
	 * @return
	 */
	String checkPaymentStatus(String transactionId);

	/**
	 * 生成订单
	 *
	 * @param dto
	 * @return
	 */
	Result<LinePayResponseVO.Info> generateOrders(LinePaymentRequestDTO dto);

	/**
	 * 订单确认支付
	 *
	 * @param transactionId
	 * @param currency
	 * @param amount
	 * @return
	 */
	Result<LinePayResponseVO.Info> confirmOrders(String transactionId, String currency, BigDecimal amount);

}
