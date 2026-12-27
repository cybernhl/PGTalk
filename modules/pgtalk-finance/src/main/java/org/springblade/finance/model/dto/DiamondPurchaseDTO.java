package org.springblade.finance.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Tyd
 * @date 2021/07/15 17:55
 */
@Data
@ApiModel(value = "购买钻石")
public class DiamondPurchaseDTO {

	@ApiModelProperty("账户")
	private String account;

	@ApiModelProperty("户名")
	private String payee;

	@ApiModelProperty("id")
	private Long id;

	@ApiModelProperty("銀行id")
	private Long bankId;
}
