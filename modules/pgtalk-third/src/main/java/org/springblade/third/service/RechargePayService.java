package org.springblade.third.service;

import org.springblade.common.utils.ApiResult;
import org.springblade.common.utils.Result;
import org.springblade.third.model.dto.PgRechargeOrderDTO;
import org.springblade.third.model.vo.RechargeOrderVO;

import java.math.BigDecimal;

public interface RechargePayService {
	Result generateRechargeCode(Long userId, BigDecimal amount);

	ApiResult<RechargeOrderVO> generateRechargeOrder(PgRechargeOrderDTO pgRechargeOrderDTO);

	ApiResult<RechargeOrderVO> confirmRecharge(PgRechargeOrderDTO pgRechargeOrderDTO);

	ApiResult<RechargeOrderVO> cancelRecharge(PgRechargeOrderDTO pgRechargeOrderDTO);

	ApiResult<RechargeOrderVO> queryRechargeRecord(PgRechargeOrderDTO pgRechargeOrderDTO);
}
