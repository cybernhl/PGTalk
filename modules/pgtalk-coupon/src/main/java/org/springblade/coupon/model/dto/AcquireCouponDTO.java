package org.springblade.coupon.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 領取優惠券
 *
 * @author Tyd
 * @date 2022/02/18 10:39
 */
@Data
public class AcquireCouponDTO implements Serializable {

	@ApiModelProperty("活動ID")
	private Long activityId;

	@ApiModelProperty("優惠券碼")
	private String couponCode;
}
