package org.springblade.finance.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Tyd
 * @date 2021/06/23 17:04
 */
@Data
@ApiModel
public class PurchaseOrderDTO {
	@ApiModelProperty(value = "产品Id", required = true)
	private String productId;
}
