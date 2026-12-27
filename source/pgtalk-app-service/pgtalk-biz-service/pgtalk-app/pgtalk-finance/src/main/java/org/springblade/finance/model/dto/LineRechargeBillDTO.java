package org.springblade.finance.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 汇款
 *
 * @author Tyd
 * @date 2021-03-31 11:21
 */
@Data
public class LineRechargeBillDTO implements Serializable {

	@ApiModelProperty("汇款Id")
	private Long remittanceId;

	@ApiModelProperty("订单Id")
	private String orderId;

	@ApiModelProperty("票据")
	private String bill;
}
