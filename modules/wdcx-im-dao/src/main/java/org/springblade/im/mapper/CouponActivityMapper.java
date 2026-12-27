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
package org.springblade.im.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Param;
import org.springblade.coupon.entity.CouponActivity;
import org.springblade.coupon.vo.CouponActivityDetailVO;
import org.springblade.coupon.vo.CouponActivityVO;
import org.springblade.im.excel.CouponActivityExcelVo;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 優惠券活動 Mapper 接口
 *
 * @author BladeX
 * @since 2022-02-16
 */
public interface CouponActivityMapper extends BaseMapper<CouponActivity> {

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @return
	 */
	List<CouponActivityVO> selectCouponActivityPage(@Param("page") IPage page, @Param(Constants.WRAPPER) Wrapper<CouponActivity> wrapper);

    /**
     * 导出
     *
     * @param wrapper
     * @return
     */
    List<CouponActivityExcelVo> exportCouponActivity(@Param(Constants.WRAPPER) Wrapper<CouponActivity> wrapper);

	List<CouponActivityDetailVO> getCouponActivityListVO(@Param("page") IPage page, @Param("userId") Long userId);

	List<CouponActivity> getCouponCampaignExpiredList(@Param("nowTime") LocalDateTime nowTime);
}
