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
package org.springblade.im.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.mp.support.Condition;
import org.springblade.coupon.entity.Coupon;
import org.springblade.coupon.vo.CouponVO;
import org.springblade.im.excel.CouponExcelVo;
import org.springblade.im.mapper.CouponMapper;
import org.springblade.im.service.ICouponService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 用戶優惠券 服务实现类
 *
 * @author BladeX
 * @since 2022-02-16
 */
@Service
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements ICouponService {

	@Override
	public IPage<CouponVO> selectCouponPage(IPage<CouponVO> page, CouponVO coupon) {
		return page.setRecords(baseMapper.selectCouponPage(page, coupon));
	}

    @Override
    public List<CouponExcelVo> exportCoupon(Coupon coupon) {
        return baseMapper.exportCoupon(Condition.getQueryWrapper(coupon));
    }
}
