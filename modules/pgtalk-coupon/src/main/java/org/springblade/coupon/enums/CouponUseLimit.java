package org.springblade.coupon.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 優惠券使用限制
 *
 * @author Tyd
 * @date 2022/02/17 9:36
 */
@Getter
@AllArgsConstructor
public enum CouponUseLimit {

	通用(0),
	商家(1),
	;

	private int type;

}
