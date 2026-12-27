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

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.mp.support.Condition;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.coupon.dto.CouponActivityDTO;
import org.springblade.coupon.entity.CouponActivity;
import org.springblade.coupon.entity.CouponTemplate;
import org.springblade.coupon.vo.CouponActivityVO;
import org.springblade.im.activity.entity.ConcertOrder;
import org.springblade.im.activity.enums.TicketStatus;
import org.springblade.im.excel.CouponActivityExcelVo;
import org.springblade.im.mapper.CouponActivityMapper;
import org.springblade.im.movie.entity.Movie;
import org.springblade.im.service.ICouponActivityService;
import org.springblade.im.service.ICouponTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

/**
 * 優惠券活動 服务实现类
 *
 * @author BladeX
 * @since 2022-02-16
 */
@Service
public class CouponActivityServiceImpl extends ServiceImpl<CouponActivityMapper, CouponActivity> implements ICouponActivityService {

	@Autowired
	private ICouponTemplateService templateService;
	@Autowired
	private TransactionTemplate transactionTemplate;

	/**
	 * 自定义分页
	 *
	 * @param page
	 * @param couponActivity
	 * @return
	 */
	@Override
	public IPage<CouponActivityVO> selectCouponActivityPage(IPage<CouponActivityVO> page, CouponActivityDTO couponActivity) {
		QueryWrapper<CouponActivity> queryWrapper = new QueryWrapper<>();
		queryWrapper.lambda()
			.ge(Func.isNotEmpty(couponActivity.getSearchStartTime()), CouponActivity::getBeginTime, couponActivity.getSearchStartTime())
			.le(Func.isNotEmpty(couponActivity.getSearchEndTime()), CouponActivity::getEndTime, couponActivity.getSearchEndTime())
			.like(Func.isNotEmpty(couponActivity.getName()), CouponActivity::getName, couponActivity.getName())
			.eq(Func.isNotEmpty(couponActivity.getStatus()), CouponActivity::getStatus, couponActivity.getStatus())
			.eq(Func.isNotEmpty(couponActivity.getGiveType()),CouponActivity::getGiveType,couponActivity.getGiveType())
			.eq(Func.isNotEmpty(couponActivity.getCouponCategory()),CouponActivity::getCouponCategory,couponActivity.getCouponCategory())
			.eq(Func.isNotEmpty(couponActivity.getTemplateId()),CouponActivity::getTemplateId,couponActivity.getTemplateId())
			.orderByAsc(CouponActivity::getSort)
			.orderByDesc(CouponActivity::getCreateTime)
		;
		return page.setRecords(baseMapper.selectCouponActivityPage(page, queryWrapper));
	}

	@Override
	public List<CouponActivityExcelVo> exportCouponActivity(CouponActivity couponActivity) {
		return baseMapper.exportCouponActivity(Condition.getQueryWrapper(couponActivity));
	}

	@Transactional
	@Override
	public boolean saveCouponActivity(CouponActivityDTO activityDTO) {
		CouponActivity couponActivity = BeanUtil.copyProperties(activityDTO, CouponActivity.class);
		if (couponActivity == null) {
			return false;
		}
		CouponTemplate couponTemplate = templateService.lambdaQuery().eq(CouponTemplate::getId, couponActivity.getTemplateId()).one();
		if (couponTemplate == null) {
			return false;
		}
		couponActivity.setCreateTime(LocalDateTime.now());
		couponActivity.setUpdateTime(LocalDateTime.now());
		couponActivity.setCouponName(couponTemplate.getName());
		couponActivity.setCouponCategory(couponTemplate.getCategory());
		if (couponActivity.getUnlimited() == 1) {
			couponActivity.setAmount(999999999);
			couponActivity.setStock(999999999);
		} else {
			couponActivity.setStock(activityDTO.getAmount());
		}
		boolean save = save(couponActivity);
		if (!save) {
			return false;
		}
		return true;
	}

	@Override
	public void handlingExpiredCouponCampaigns() {
		LocalDateTime nowTime = LocalDateTime.now();
		List<CouponActivity> couponCampaignExpiredList = baseMapper.getCouponCampaignExpiredList(nowTime);
		if (!couponCampaignExpiredList.isEmpty()){
			couponCampaignExpiredList.stream().forEach(item -> {
					item.setStatus(3);
					item.setUpdateTime(LocalDateTime.now());
					updateById(item);
				}
			);
		}
	}
}
