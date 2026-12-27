package org.springblade.finance.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Tyd
 * @date 2021/06/23 17:56
 */
@Data
@ApiModel
public class ExchangeDTO {

	@ApiModelProperty(value = "id")
	private Long id;

	@ApiModelProperty(value = "支付密码")
	private String payPwd;

	@ApiModelProperty(value = "兑换类型 0 PGP兑换 1 PT兑换")
	private Integer exchangeType = 0;

}
