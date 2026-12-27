package org.springblade.im.finance.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 消费滿贈記錄實體類
 *
 * @author BladeX
 * @since 2021-03-22
 */
@Data
public class ConsumerPresentationRecordActivity {
	private static final long serialVersionUID = 1L;

	private Long userId;
	private Long destId;
	private BigDecimal realMoney;
}
