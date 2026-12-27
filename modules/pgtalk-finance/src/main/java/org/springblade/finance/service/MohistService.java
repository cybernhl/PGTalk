package org.springblade.finance.service;


import org.springblade.common.utils.ApiResult;

import java.math.BigDecimal;

public interface MohistService {
	/**
	 * 储值
	 *
	 * @param money
	 */
	void save(BigDecimal money);
	/**
	 * 储值
	 * @param userId
	 * @param transactionId
	 * @param money
	 * @param tradeType
	 */
    void save(Long userId, String transactionId, BigDecimal money, Integer tradeType);

	/**
	 * 消费
	 * @param userId
	 * @param transactionId
	 * @param money
	 * @param tradeType
	 */
	void use(Long userId, String transactionId, BigDecimal money, Integer tradeType);

	/**
	 * 消费退费
	 *
	 * @param money
	 */
	void refund(BigDecimal money);

	/**
	 * 储值退费
	 *
	 * @param money
	 */
	void saveRefund(BigDecimal money);

	ApiResult open(String account);

	ApiResult query();
}
