/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.coupon.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.api.R;
import org.springblade.coupon.dto.SettlementInfo;
import org.springblade.coupon.entity.Coupon;
import org.springblade.coupon.model.dto.AcquireCouponDTO;
import org.springblade.coupon.model.dto.ComputeCouponDTO;
import org.springblade.coupon.model.vo.UserCouponDetailVO;
import org.springblade.coupon.model.vo.UserCouponListVO;
import org.springblade.coupon.vo.SettlementResult;

import java.util.List;

/**
 * 用戶優惠券 服务类
 *
 * @author BladeX
 * @since 2022-02-16
 */
public interface ICouponService extends IService<Coupon> {

	boolean updateUserCouponStatus(Long userId, String couponId, Integer status, Integer orderType, String associateId);

	R<SettlementResult> settlement(SettlementInfo settlementInfo);

	Integer getCouponActivityCount(Long userId, Long activityId);

	/**
	 * 領取優惠券
	 * @param userId
	 * @param exchangeCouponDTO
	 * @return
	 */
	Result<Integer> acquireCoupon(Long userId, AcquireCouponDTO exchangeCouponDTO);

	/**
	 * 兌換優惠券
	 * @param userId
	 * @param exchangeCouponDTO
	 * @return
	 */
	Result<Boolean> exchangeCoupon(Long userId, AcquireCouponDTO exchangeCouponDTO);

    PgPage<UserCouponListVO> getUserCouponList(Long userId, Integer status, PageDTO pageDTO);

	List<UserCouponListVO> getAvailableCoupon(Long userId, ComputeCouponDTO dto);

    UserCouponDetailVO getUserCouponDetail(Long userId, String couponId);

	void handlingExpiredCoupons();
}
