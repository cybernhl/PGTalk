package org.springblade.coupon.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.coupon.dto.SettlementInfo;
import org.springblade.coupon.vo.SettlementResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_COUPON_NAME
)
public interface ICouponClient {

	String API_PREFIX = "/client";
	String COMPUTE_COUPON_RULE = API_PREFIX + "/compute-coupon-rule";
	String UPDATE_USER_COUPON_STATUS = API_PREFIX + "/update-user-coupon-status";
	String HANDLING_EXPIRED_COUPONS = API_PREFIX + "/handling-expired-coupons";

	@PostMapping(COMPUTE_COUPON_RULE)
	R<SettlementResult> computeCouponRule(@RequestBody SettlementInfo settlementInfo);

	@PostMapping(UPDATE_USER_COUPON_STATUS)
	R<Boolean> updateUserCouponStatus(@RequestParam Long userId, @RequestParam String couponId, @RequestParam Integer status, @RequestParam Integer orderType, @RequestParam String associateId);

	@PostMapping(HANDLING_EXPIRED_COUPONS)
	R handlingExpiredCoupons();
}
