package org.springblade.third.service;


import org.springblade.common.utils.Result;

import java.math.BigDecimal;

public interface DouWalletApiService {
    /**
     * 绑定
     *
     * @param userId
     * @param platformAccount
     * @param thirdAccount
     * @param authCode
     * @return
     */
    Result bind(Long userId, String platformAccount, String thirdAccount, String authCode);

    /**
     * 解除绑定
     *
     * @param token
     * @return
     */
    Result unBind(String token);

    /**
     * 获取用户资料
     *
     * @param token
     * @return
     */
    Result getUser(String token);

    /**
     * 获取币别
     * @return
     */
    Result getCurrency();

    /**
     * 获取余额
     *
     * @param token
     * @return
     */
    Result getBalance(String token);

    /**
     * 提现
     *
     * @param token
     * @param title
     * @param srcPoId
     * @param pwTrade
     * @param amount
     * @return
     */
    Result withdraw(String token, String title, String srcPoId, String pwTrade, BigDecimal amount);
}
