package org.springblade.coupon.controller;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springblade.common.annotation.LoginUser;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.utils.Func;
import org.springblade.coupon.model.dto.AcquireCouponDTO;
import org.springblade.coupon.model.dto.ComputeCouponDTO;
import org.springblade.coupon.model.vo.UserCouponDetailVO;
import org.springblade.coupon.model.vo.UserCouponListVO;
import org.springblade.coupon.service.ICouponActivityService;
import org.springblade.coupon.service.ICouponService;
import org.springblade.coupon.vo.CouponActivityDetailVO;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import springfox.documentation.annotations.ApiIgnore;

import java.util.List;

/**
 * 優惠券
 *
 * @author Tyd
 * @date 2022/02/16 14:50
 */
@RestController
@RequestMapping("/coupon")
@Api(tags = "優惠券")
public class CouponController {

	@Autowired
	private ICouponService couponService;
	@Autowired
	private ICouponActivityService couponActivityService;

	@ApiOperation("用戶優惠券")
	@GetMapping("/userCoupons")
	public Result<PgPage<UserCouponListVO>> userCoupons(@ApiIgnore @LoginUser Long loginUserId, Integer status, PageDTO pageDTO) {
		return Result.data(couponService.getUserCouponList(loginUserId, status, pageDTO));
	}

	@ApiOperation("優惠券詳情")
	@GetMapping("/detail/{couponId}")
	public Result<UserCouponDetailVO> detail(@ApiIgnore @LoginUser Long loginUserId,@PathVariable("couponId") String couponId) {
		UserCouponDetailVO userCouponDetail = couponService.getUserCouponDetail(loginUserId, couponId);
		if (Func.isEmpty(userCouponDetail)) {
			return Result.createFail(TipConstant.COUPON_DOES_NOT_EXIST);
		}
		return Result.data(userCouponDetail);
	}

	@ApiOperation("可用優惠券")
	@PostMapping("/available")
	public Result<List<UserCouponListVO>> getAvailableCoupon(@ApiIgnore @LoginUser Long loginUserId, @RequestBody ComputeCouponDTO dto) {
		return Result.data(couponService.getAvailableCoupon(loginUserId, dto));
	}

	@ApiOperation("優惠券活動")
	@GetMapping("/activity")
	public Result<PgPage<CouponActivityDetailVO>> activity(@ApiIgnore @LoginUser Long loginUserId, PageDTO pageDTO) {
		return Result.data(couponActivityService.getCouponActivityList(loginUserId, pageDTO));
	}

	@ApiOperation("優惠券活動詳情")
	@GetMapping("/activity/{activityId}")
	public Result<CouponActivityDetailVO> activityDetail(@ApiIgnore @LoginUser Long loginUserId, @PathVariable("activityId") Long activityId) {
		CouponActivityDetailVO couponActivityDetail = couponActivityService.getCouponActivityDetail(loginUserId, activityId);
		if (Func.isEmpty(couponActivityDetail)) {
			return Result.createFail(TipConstant.ACTIVITY_IS_OVER);
		}
		return Result.data(couponActivityDetail);
	}

	@ApiOperation("領取優惠券")
	@PostMapping("/acquireCoupon")
	public Result<Integer> acquireCoupon(@ApiIgnore @LoginUser Long loginUserId, @RequestBody AcquireCouponDTO dto) {
		return couponService.acquireCoupon(loginUserId, dto);
	}

	@ApiOperation("兌換優惠券")
	@PostMapping("/exchangeCoupon")
	public Result<Boolean> exchangeCoupon(@ApiIgnore @LoginUser Long loginUserId, @RequestBody AcquireCouponDTO dto) {
		return couponService.exchangeCoupon(loginUserId, dto);
	}
}
