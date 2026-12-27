package org.springblade.third.service;


import org.springblade.common.utils.ApiResult;
import org.springblade.common.utils.Result;
import org.springblade.im.finance.dto.OrderDTO;
import org.springframework.transaction.annotation.Transactional;

public interface ThirdRechargeService {

	Result getMain(long userId, String type);

	@Transactional
	Result recharge(OrderDTO dto);

	/**
     * 充值
     *
     * @param data
     * @return
     */
    ApiResult recharge(String data);
}
