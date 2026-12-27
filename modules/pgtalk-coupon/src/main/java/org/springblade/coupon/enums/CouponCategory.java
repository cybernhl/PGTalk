package org.springblade.coupon.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CouponCategory {

	立減(0),
	滿減(1),
	;

	private int type;
}
