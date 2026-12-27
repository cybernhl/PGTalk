package org.springblade.coupon.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 計算優惠券
 *
 * @author Tyd
 * @date 2022/02/18 10:39
 */
@Data
public class ComputeCouponDTO implements Serializable {

	@ApiModelProperty("訂單類型 0 二維碼支付 1 大車隊 4 外送 5 外送小費 6 PGTV 7 宗教祈福 8 第三方PG支付 9 演唱會 ")
	private Integer orderType;

	@ApiModelProperty("訂單價格")
	private BigDecimal money;

	@ApiModelProperty("關聯")
	private String associateId;
}
