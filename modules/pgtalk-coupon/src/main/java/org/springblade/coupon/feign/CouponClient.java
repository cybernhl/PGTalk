package org.springblade.coupon.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.coupon.dto.SettlementInfo;
import org.springblade.coupon.service.ICouponService;
import org.springblade.coupon.vo.SettlementResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 優惠券
 *
 * @author Tyd
 * @date 2022/02/16 17:54
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class CouponClient implements ICouponClient {

	@Autowired
	private ICouponService couponService;

	@Override
	public R<SettlementResult> computeCouponRule(SettlementInfo settlementInfo) {
		return couponService.settlement(settlementInfo);
	}

	@Override
	public R<Boolean> updateUserCouponStatus(Long userId, String couponId, Integer status, Integer orderType, String associateId) {
		return R.data(couponService.updateUserCouponStatus(userId, couponId, status, orderType, associateId));
	}

	@Override
	public R handlingExpiredCoupons() {
		couponService.handlingExpiredCoupons();
		return R.status(true);
	}
}
