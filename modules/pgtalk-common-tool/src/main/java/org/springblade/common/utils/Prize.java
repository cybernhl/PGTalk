package org.springblade.common.utils;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @author Tyd
 * @date 2020/4/1 20:38
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Prize {

	/**
	 * 奖品唯一标示
	 */
	private Integer prizeId;

	/**
	 * 中奖概率
	 */
	private BigDecimal probability;

	/**
	 * 奖品数量
	 */
	private Integer quantity;

	public Prize(Integer prizeId, Integer quantity) {
		this.prizeId = prizeId;
		this.quantity = quantity;
	}
}
