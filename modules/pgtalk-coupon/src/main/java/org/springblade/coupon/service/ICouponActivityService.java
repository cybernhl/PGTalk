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
import org.springblade.coupon.entity.CouponActivity;
import org.springblade.coupon.vo.CouponActivityDetailVO;

/**
 * 優惠券活動 服务类
 *
 * @author BladeX
 * @since 2022-02-16
 */
public interface ICouponActivityService extends IService<CouponActivity> {


    PgPage<CouponActivityDetailVO> getCouponActivityList(Long userId, PageDTO pageDTO);

	CouponActivity getCouponActivity(Long activityId);

	boolean updateCouponActivityStock(Long activityId);

	CouponActivity getExchangeCouponActivity(String couponCode);

	CouponActivityDetailVO getCouponActivityDetail(Long userId, Long activityId);
}
