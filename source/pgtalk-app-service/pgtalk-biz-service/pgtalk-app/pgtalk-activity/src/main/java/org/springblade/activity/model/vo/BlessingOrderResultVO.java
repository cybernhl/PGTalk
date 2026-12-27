package org.springblade.activity.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 祈福下單結果
 * @author Tyd
 * @date 2022/01/06 15:46
 */
@Data
@Accessors(chain = true)
public class BlessingOrderResultVO implements Serializable {

	@ApiModelProperty("支付金額")
	private BigDecimal totalPrice;

	@ApiModelProperty("訂單號")
	private String orderNo;

	@ApiModelProperty("商家ID")
	private Long businessId;

}
