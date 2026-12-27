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
package org.springblade.coupon.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.coupon.entity.CouponActivity;
import org.springblade.coupon.service.ICouponActivityService;
import org.springblade.coupon.vo.CouponActivityDetailVO;
import org.springblade.im.mapper.CouponActivityMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 優惠券活動 服务实现类
 *
 * @author BladeX
 * @since 2022-02-16
 */
@Service
public class CouponActivityServiceImpl extends ServiceImpl<CouponActivityMapper, CouponActivity> implements ICouponActivityService {

	@Override
	public PgPage<CouponActivityDetailVO> getCouponActivityList(Long userId, PageDTO pageDTO) {
		Page<CouponActivityDetailVO> page = new Page(pageDTO.getPageNo(), pageDTO.getPageSize());
		List<CouponActivityDetailVO> couponActivityListVO = baseMapper.getCouponActivityListVO(page, userId);
		List<CouponActivityDetailVO> listVOS = couponActivityListVO.parallelStream()
			.map(item -> {
				item.setGiveStatus(0);
				if (item.getGiveNum() >= item.getGiveLimit()) {
					item.setGiveStatus(1);
				}
				if (item.getUnlimited() == 0 && item.getStock() == 0) {
					item.setGiveStatus(2);
				}
				return item;
			}).collect(Collectors.toList());
		return PgPage.of(page.setRecords(listVOS));
	}

	@Override
	public CouponActivity getCouponActivity(Long activityId) {
		return this.lambdaQuery().eq(CouponActivity::getId, activityId).eq(CouponActivity::getStatus, IsEnable.enabled.getCode()).one();
	}

	@Override
	@RedisLock(value = "UpdateCouponActivityStockLock:", param = "#activityId", type = LockType.REENTRANT)
	public boolean updateCouponActivityStock(Long activityId) {
		boolean update = this.update(Wrappers.<CouponActivity>lambdaUpdate()
			.eq(CouponActivity::getId, activityId)
			.gt(CouponActivity::getStock, 0)
			.setSql("stock = stock - 1")
		);
		if (!update) {
			throw new ServiceException("優惠券已領完");
		}
		return true;
	}

	@Override
	public CouponActivity getExchangeCouponActivity(String couponCode) {
		return this.lambdaQuery().eq(CouponActivity::getCodeType, 1).eq(CouponActivity::getCouponCode, couponCode).eq(CouponActivity::getStatus, IsEnable.enabled.getCode()).one();
	}

	@Override
	public CouponActivityDetailVO getCouponActivityDetail(Long userId, Long activityId) {
		LocalDateTime now = LocalDateTime.now();
		String sql = String.format("(select count(activity_id) from im_coupon where im_coupon_activity.id = activity_id and user_id = %s) AS give_num", userId);
		Map<String, Object> resultMap = this.getMap(Wrappers.<CouponActivity>query().select("*", sql).lambda()
			.eq(CouponActivity::getStatus, IsEnable.enabled.getCode())
			.le(CouponActivity::getBeginTime, now).ge(CouponActivity::getEndTime, now)
			.notIn(CouponActivity::getGiveType, 0, 2)
			.eq(CouponActivity::getId, activityId)
		);
		if (Func.isEmpty(resultMap)) {
			return null;
		}
		CouponActivityDetailVO detailVO = JSONObject.parseObject(Func.toJson(resultMap), CouponActivityDetailVO.class);
		detailVO.setGiveStatus(0);
		if (detailVO.getGiveNum() >= detailVO.getGiveLimit()) {
			detailVO.setGiveStatus(1);
		}
		if (detailVO.getUnlimited() == 0 && detailVO.getStock() == 0) {
			detailVO.setGiveStatus(2);
		}
		return detailVO;
	}
}
