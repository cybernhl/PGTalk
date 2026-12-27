package org.springblade.coupon.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

@Data
@Accessors(chain = true)
public class SettlementResult {

	@ApiModelProperty("優惠券ID")
	private String couponId;

	@ApiModelProperty("訂單金額")
	private BigDecimal orderMoney;

	@ApiModelProperty("優惠金額")
	private BigDecimal couponDiscountMoney;

	@ApiModelProperty("結算金額")
	private BigDecimal settlementMoney;

	@ApiModelProperty("是否可以與其他優惠一起使用")
	private Boolean isUseWithOtherOffers;
}
