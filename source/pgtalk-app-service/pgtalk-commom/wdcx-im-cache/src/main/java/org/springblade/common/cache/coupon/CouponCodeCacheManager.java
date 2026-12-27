package org.springblade.common.cache.coupon;

import org.springblade.core.redis.cache.BladeStringRedis;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 優惠券券碼緩存
 *
 * @author Tyd
 * @date 2022/02/17 16:02
 */
@Component
public class CouponCodeCacheManager {

	@Autowired
	private BladeStringRedis bladeStringRedis;

	public static final String COUPON_ACTIVITY = "Coupon_Activity_Code:";

	public String tryToAcquireCouponCodeFromCache(Long activityId) {
		return bladeStringRedis.lPop(COUPON_ACTIVITY + activityId);
	}
}
