package org.springblade.im.service;

import org.springblade.core.tool.api.R;

import java.math.BigDecimal;

public interface IMohistService {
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

	R open(String account);

	R query();
}
