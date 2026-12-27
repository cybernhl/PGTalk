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
package org.springblade.im.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.coupon.dto.CouponActivityDTO;
import org.springblade.coupon.entity.CouponActivity;
import org.springblade.coupon.vo.CouponActivityVO;
import org.springblade.im.activity.dto.ConcertActivityDTO;
import org.springblade.im.excel.CouponActivityExcelVo;

import java.util.List;

/**
 * 優惠券活動 服务类
 *
 * @author BladeX
 * @since 2022-02-16
 */
public interface ICouponActivityService extends IService<CouponActivity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param couponActivity
	 * @return
	 */
	IPage<CouponActivityVO> selectCouponActivityPage(IPage<CouponActivityVO> page, CouponActivityDTO couponActivity);

    /**
     * 导出
     *
     * @param couponActivity
     * @return
     */
    List<CouponActivityExcelVo> exportCouponActivity(CouponActivity couponActivity);

	boolean saveCouponActivity (CouponActivityDTO activityDTO);

	//處理過期優惠券活動
	void handlingExpiredCouponCampaigns();
}
