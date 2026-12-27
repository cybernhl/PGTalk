package org.springblade.activity.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 演唱會退票
 *
 * @author Tyd
 * @date 2022/03/23 18:56
 */
@Data
@Accessors(chain = true)
public class ConcertRefundVO implements Serializable {

	@ApiModelProperty(value = "訂單號")
	private String orderNo;

	@ApiModelProperty(value = "門票類型 0 會員票 1 學生票 2 校外票 3 大型演唱會門票 4 身心障礙優惠票 5 身心障礙陪同票")
	private Integer ticketType;

	@ApiModelProperty(value = "是否購買陪同票 0 否 1 是")
	private Integer accompany;

	@ApiModelProperty(value = "訂單金額")
	private BigDecimal payment;

	@ApiModelProperty(value = "手續費")
	private BigDecimal handlingFee;

	@ApiModelProperty(value = "退款金額")
	private BigDecimal refundAmount;

}
