package org.springblade.finance.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 汇款
 *
 * @author Tyd
 * @date 2021-03-31 11:21
 */
@Data
public class LineRechargeDTO implements Serializable {

	@ApiModelProperty("账户")
	private String account;

	@ApiModelProperty("户名")
	private String payee;

	@ApiModelProperty("金額")
	private BigDecimal money;

	@ApiModelProperty("銀行id")
	private Long bankId;
}
