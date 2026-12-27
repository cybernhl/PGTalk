package org.springblade.im.third.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 外送订单报价VO
 *
 * @author Tyd
 * @date 2021/09/24 11:35
 */
@Data
@Accessors(chain = true)
public class DeliveryQuotationOrderVO implements Serializable {

	@ApiModelProperty("订单号")
	private Long orderId;

	@ApiModelProperty("订单金额")
	private String orderAmount;

	@ApiModelProperty("服务费")
	private String serviceCharge;

	@ApiModelProperty("商家ID")
	private Long businessId;

}
