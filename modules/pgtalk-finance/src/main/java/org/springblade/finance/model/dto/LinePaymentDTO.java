package org.springblade.finance.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * LinePay汇款
 *
 * @author Tyd
 * @date 2021/07/15 15:29
 */
@Data
public class LinePaymentDTO implements Serializable {

	@ApiModelProperty("銀行id")
	private Long bankId;

	@ApiModelProperty("金额")
	private Integer amount;

	@ApiModelProperty(value = "产品记录Id")
	private Long productId;

	@ApiModelProperty(value = "应用类型 0 APP 1 WEB")
	private Integer appType;
}
