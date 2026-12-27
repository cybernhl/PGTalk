package org.springblade.third.service;


import org.springblade.common.utils.ApiResult;

import java.math.BigDecimal;

public interface CqHaircutApiService {

    /**
     * 用户是否存在
     * @param phone
     * @return
     */
    ApiResult isExistUser(String phone);

    /**
     * 获取余额
     *
     * @param phone
     * @return
     */
    ApiResult getBalance(String phone);

    /**
     * 提现
     *
     * @param phone
     * @param orderNo
     * @param amount
     * @return
     */
    ApiResult recharge(String phone, String orderNo, BigDecimal amount);
}
