package org.springblade.coupon.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;


/**
 * 優惠規則
 */
@Data
@Accessors(chain = true)
public class DiscountRule implements Serializable {

	@ApiModelProperty("额度: 满减(20), 折扣(85), 立减(10)")
	private Integer amount;

	@ApiModelProperty("基准,需要满多少才可以用")
	private Integer base;
}
