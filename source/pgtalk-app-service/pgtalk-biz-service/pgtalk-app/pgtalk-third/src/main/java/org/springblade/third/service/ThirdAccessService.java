package org.springblade.third.service;

import org.springblade.common.utils.Result;
import org.springblade.im.finance.dto.OrderDTO;
import org.springblade.im.finance.enums.ThirdType;

import java.math.BigDecimal;
import java.util.List;

/**
 * 第三方接入接口
 *
 * @author Tyd
 * @date 2020/3/12 10:56
 */
public interface ThirdAccessService {

    /**
     * 实例所支持的状态类型
     * @return
     */
    ThirdType getType();

    /**
     * 授权
     * @return
     */
	Result authorization();

    /**
     * 获取用户信息
     * @param data
     * @return
     */
	Result getUserInfo(String data);

    /**
     * 加钱
     * @param userId
     * @param amount
     * @return
     */
	Result addMoney(Long userId, String currency, BigDecimal amount);

    /**
     * 扣钱
     * @param userId
     * @param amount
     * @return
     */
	Result subMoney(Long userId, String currency, BigDecimal amount);

    /**
     * 获取用户资产
     * @param userId
     * @param currencyList
     * @return
     */
	Result getBalance(long userId, List<String> currencyList);

    /**
     * 兑换
     * @param orderDTO
     * @return
     */
	Result exchange(OrderDTO orderDTO);

    /**
     * 处理汇率
     * @param currency
     * @return
     */
    BigDecimal processingExchangeRate(String currency);
}
