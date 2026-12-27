package org.springblade.im.activity.dto;

import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 線下儲值
 *
 * @author Tyd
 * @date 2022-10-26 9:41
 */
@Data
@Accessors(chain = true)
public class LineRechargeVO implements Serializable {

	private String orderNo;

	private Long userId;

	private BigDecimal amount;

	private Integer rechargeMode;
}
