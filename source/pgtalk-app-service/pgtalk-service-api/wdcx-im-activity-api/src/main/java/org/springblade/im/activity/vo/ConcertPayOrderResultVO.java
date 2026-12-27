package org.springblade.im.activity.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springblade.common.json.BigDecimalToStringSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 演唱會下單結果
 *
 * @author Tyd
 * @date 2022/02/09 18:53
 */
@Data
@Accessors(chain = true)
public class ConcertPayOrderResultVO implements Serializable {

	@ApiModelProperty(value = "訂單號")
	private String orderNo;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "訂單金額")
	private BigDecimal payment;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "折扣金額")
	private BigDecimal discountMoney;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "優惠券折扣金額")
	private BigDecimal couponDiscountMoney;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "PT折扣金額")
	private BigDecimal ptDiscountMoney;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "實付金額")
	private BigDecimal realMoney;

	@ApiModelProperty(value = "支付時間")
	private String payTime;
}
