package org.springblade.finance.model.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Tyd
 * @date 2021/06/25 9:52
 */
@Data
@ApiModel("兑换钱包余额")
public class ExchangeVO {

	@ApiModelProperty("pgp")
	private BigDecimal money = BigDecimal.ZERO;

	@ApiModelProperty("钻石")
	private BigDecimal diamond = BigDecimal.ZERO;

	@ApiModelProperty("pt")
	private BigDecimal ptMoney = BigDecimal.ZERO;
}
