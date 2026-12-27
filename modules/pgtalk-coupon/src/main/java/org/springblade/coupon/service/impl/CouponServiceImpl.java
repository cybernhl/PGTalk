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

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.OrderType;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.coupon.dto.SettlementInfo;
import org.springblade.coupon.entity.Coupon;
import org.springblade.coupon.entity.CouponActivity;
import org.springblade.coupon.entity.CouponTemplate;
import org.springblade.coupon.enums.CouponCategory;
import org.springblade.coupon.enums.CouponStatus;
import org.springblade.coupon.enums.CouponUseLimit;
import org.springblade.coupon.enums.PeriodType;
import org.springblade.coupon.factory.CouponSettlementFactory;
import org.springblade.coupon.model.dto.AcquireCouponDTO;
import org.springblade.coupon.model.dto.ComputeCouponDTO;
import org.springblade.coupon.model.vo.CouponRule;
import org.springblade.coupon.model.vo.UserCouponDetailVO;
import org.springblade.coupon.model.vo.UserCouponListVO;
import org.springblade.coupon.service.ICouponActivityService;
import org.springblade.coupon.service.ICouponService;
import org.springblade.coupon.service.ICouponTemplateService;
import org.springblade.coupon.vo.DiscountRule;
import org.springblade.coupon.vo.Expiration;
import org.springblade.coupon.vo.SettlementResult;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.mapper.CouponMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionCallbackWithoutResult;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用戶優惠券 服务实现类
 *
 * @author BladeX
 * @since 2022-02-16
 */
@Service
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements ICouponService {

	@Autowired
	private CouponSettlementFactory couponSettlementFactory;
	@Autowired
	private TransactionTemplate transactionTemplate;
	@Autowired
	private ICouponTemplateService couponTemplateService;
	@Autowired
	private ICouponActivityService couponActivityService;

	private Coupon getUserCoupon(Long userId, String couponId) {
		return this.lambdaQuery().eq(Coupon::getUserId, userId).eq(Coupon::getId, couponId).one();
	}

	@Override
	@Transactional(rollbackFor = Exception.class)
	public boolean updateUserCouponStatus(Long userId, String couponId, Integer status, Integer orderType, String associateId) {
		return this.lambdaUpdate().eq(Coupon::getUserId, userId).eq(Coupon::getId, couponId)
			.set(Coupon::getStatus, status)
			.set(Coupon::getAssociateId, associateId)
			.set(Coupon::getOrderType, orderType)
			.set(Coupon::getUpdateTime, LocalDateTime.now())
			.set(status == 1, Coupon::getUseTime, LocalDateTime.now())
			.update();
	}

	@Override
	public R<SettlementResult> settlement(SettlementInfo settlementInfo) {
		Long userId = settlementInfo.getUserId();
		String couponId = settlementInfo.getCouponId();
		// 校驗優惠券是否有效
		Coupon userCoupon = getUserCoupon(userId, couponId);
		if (Func.isEmpty(userCoupon)) {
			return R.fail(TipConstant.COUPON_DOES_NOT_EXIST);
		}
		if (userCoupon.getStatus() != 0) {
			return R.fail(TipConstant.COUPON_DOES_NOT_EXIST);
		}
		LocalDateTime now = LocalDateTime.now();
		// 校驗使用時間
		if (userCoupon.getBeginTime().isAfter(now)) {
			return R.fail(TipConstant.COUPON_NOT_YET_AVAILABLE);
		}
		if (userCoupon.getExpireTime().isBefore(now)) {
			return R.fail(TipConstant.COUPON_HAS_EXPIRED);
		}
		CouponTemplate couponTemplate = couponTemplateService.getCouponTemplate(userCoupon.getTemplateId());
		if (Func.isEmpty(couponTemplate)) {
			return R.fail(TipConstant.COUPON_DOES_NOT_EXIST);
		}
		// 校驗使用條件
		Integer useLimit = couponTemplate.getUseLimit();
		if (CouponUseLimit.商家.getType() == useLimit) {
			if (OrderType.QRCode.getCode() != settlementInfo.getBizType()) {
				return R.fail(TipConstant.COUPON_USAGE_CONDITIONS_ARE_NOT_MET);
			}
			List<String> list = Func.toStrList(couponTemplate.getUseRule());
			if (!list.contains(settlementInfo.getAssociate())) {
				return R.fail(TipConstant.COUPON_USAGE_CONDITIONS_ARE_NOT_MET);
			}
		}
		settlementInfo.setCouponTemplateInfo(couponTemplate);
		return R.data(couponSettlementFactory.getCouponSettlementService(couponTemplate.getCategory()).computeCouponRule(settlementInfo));
	}

	@Override
	public Integer getCouponActivityCount(Long userId, Long activityId) {
		return this.lambdaQuery().eq(Coupon::getUserId, userId).eq(Coupon::getActivityId, activityId).count();
	}

	@Override
	@RedisLock(value = "AcquireCouponLock:", param = "#userId")
	public Result<Integer> acquireCoupon(Long userId, AcquireCouponDTO acquireCouponDTO) {
		Long activityId = acquireCouponDTO.getActivityId();
		CouponActivity couponActivity = couponActivityService.getCouponActivity(activityId);
		if (Func.isEmpty(couponActivity)) {
			return Result.createFail(TipConstant.ACTIVITY_IS_OVER);
		}
		String templateId = couponActivity.getTemplateId();
		CouponTemplate couponTemplate = couponTemplateService.getCouponTemplate(templateId);
		if (Func.isEmpty(couponTemplate) || couponTemplate.getStatus() != 1) {
			return Result.createFail(TipConstant.ACTIVITY_IS_OVER);
		}
		Result<Integer> checkCouponActivity = checkCouponActivity(userId, couponActivity);
		if (!checkCouponActivity.isSuccess()) {
			return checkCouponActivity;
		}
		String couponCode = IdWorker.getIdStr();
		buildUserCouponRecord(userId, couponCode, couponActivity, couponTemplate);
		Integer couponActivityCount = checkCouponActivity.getData();
		if (couponActivityCount + 1 >= couponActivity.getGiveLimit()) {
			return Result.data(1);
		}
		if (couponActivity.getUnlimited() == 0 && couponActivity.getStock() - 1 <= 0) {
			return Result.data(2);
		}
		return Result.data(0);
	}

	/**
	 * 校驗優惠券活動
	 * @param userId
	 * @param couponActivity
	 * @return
	 */
	private Result<Integer> checkCouponActivity(Long userId, CouponActivity couponActivity) {
		LocalDateTime now = LocalDateTime.now();
		// 校驗時間
		if (now.isBefore(couponActivity.getBeginTime()) || now.isAfter(couponActivity.getEndTime())) {
			return Result.createFail(TipConstant.ACTIVITY_NOT_START);
		}
		// 判斷領取次數限制
		Integer giveLimit = couponActivity.getGiveLimit();
		Integer couponActivityCount = getCouponActivityCount(userId, couponActivity.getId());
		if (couponActivityCount >= giveLimit) {
			return Result.createFail(TipConstant.YOU_HAVE_ALREADY_RECEIVED_A_COUPON);
		}
		if (couponActivity.getUnlimited() == 0 && couponActivity.getStock() <= 0) {
			return Result.createFail(TipConstant.COUPON_HAS_RUN_OUT);
		}
		return Result.data(couponActivityCount);
	}


	@Override
	@RedisLock(value = "AcquireCouponLock:", param = "#userId")
	public Result<Boolean> exchangeCoupon(Long userId, AcquireCouponDTO acquireCouponDTO) {
		String couponCode = acquireCouponDTO.getCouponCode();
		CouponActivity exchangeCouponActivity = couponActivityService.getExchangeCouponActivity(couponCode);
		if (Func.isEmpty(exchangeCouponActivity)) {
			return Result.createFail(TipConstant.NO_SUCH_SERIAL_NUMBER);
		}
		Result checkCouponActivity = checkCouponActivity(userId, exchangeCouponActivity);
		if (!checkCouponActivity.isSuccess()) {
			return checkCouponActivity;
		}
		String templateId = exchangeCouponActivity.getTemplateId();
		CouponTemplate couponTemplate = couponTemplateService.getCouponTemplate(templateId);
		if (Func.isEmpty(couponTemplate) || couponTemplate.getStatus() != 1) {
			return Result.createFail(TipConstant.NO_SUCH_SERIAL_NUMBER);
		}
		buildUserCouponRecord(userId, couponCode, exchangeCouponActivity, couponTemplate);
		return Result.data(true);
	}

	/**
	 * 構造用戶優惠券記錄
	 * @param userId
	 * @param couponCode
	 * @param couponActivity
	 * @param couponTemplate
	 * @return
	 */
	private void buildUserCouponRecord(Long userId, String couponCode, CouponActivity couponActivity, CouponTemplate couponTemplate) {
		transactionTemplate.execute(new TransactionCallbackWithoutResult() {
			@Override
			protected void doInTransactionWithoutResult(TransactionStatus transactionStatus) {
				Coupon coupon = new Coupon();
				coupon.setUserId(userId);
				coupon.setActivityId(couponActivity.getId());
				coupon.setTemplateId(couponActivity.getTemplateId());
				coupon.setCouponName(couponTemplate.getName());
				coupon.setCouponLogo(couponTemplate.getLogo());
				coupon.setCouponCategory(couponTemplate.getCategory());
				Expiration expiration = JSON.parseObject(couponTemplate.getExpiration(), Expiration.class);
				LocalDateTime time = LocalDateTime.now();
				if (couponTemplate.getPeriodType().equals(PeriodType.SHIFT.getCode())) {
					coupon.setBeginTime(time);
					coupon.setExpireTime(time.plusDays(expiration.getPeriod()));
				} else {
					coupon.setBeginTime(expiration.getBeginTime());
					coupon.setExpireTime(expiration.getExpiredTime());
				}
				CouponRule couponRule = new CouponRule();
				BeanUtil.copyProperties(couponTemplate, couponRule);
				coupon.setCouponRule(Func.toJson(couponRule));
				coupon.setCouponCode(couponCode);
				coupon.setStatus(CouponStatus.USABLE.getCode());
				coupon.setSource(couponActivity.getGiveType());
				coupon.setCreateTime(time);
				coupon.setUpdateTime(time);
				boolean save = save(coupon);
				if (save && couponActivity.getUnlimited() == 0) {
					couponActivityService.updateCouponActivityStock(couponActivity.getId());
				}
			}
		});
	}

	@Override
	public PgPage<UserCouponListVO> getUserCouponList(Long userId, Integer status, PageDTO pageDTO) {
		Page<Coupon> recordPage = this.page(new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize()), Wrappers.<Coupon>lambdaQuery()
			.eq(Coupon::getUserId, userId)
			.eq(CouponStatus.USABLE.getCode().equals(status), Coupon::getStatus, status)
			.in(CouponStatus.USED.getCode().equals(status), Coupon::getStatus, CouponStatus.USED.getCode(), CouponStatus.EXPIRED.getCode())
			.orderByAsc(Coupon::getExpireTime)
		);
		List<Coupon> records = recordPage.getRecords();
		List<UserCouponListVO> list = records.parallelStream().map(item -> {
			UserCouponListVO userCouponListVO = new UserCouponListVO();
			userCouponListVO.setCouponId(item.getId());
			userCouponListVO.setCouponName(item.getCouponName());
			userCouponListVO.setExpireTime(item.getExpireTime());
			userCouponListVO.setCouponCategory(item.getCouponCategory());
			userCouponListVO.setCouponLogo(item.getCouponLogo());
			userCouponListVO.setStatus(item.getStatus());
			CouponRule couponRule = JSONObject.parseObject(item.getCouponRule(), CouponRule.class);
			userCouponListVO.setDiscountRule(couponRule.getDiscountRule());
			return userCouponListVO;
		}).collect(Collectors.toList());
		IPage<UserCouponListVO> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		return PgPage.of(page.setRecords(list));
	}

	@Override
	public List<UserCouponListVO> getAvailableCoupon(Long userId, ComputeCouponDTO dto) {
		Integer orderType = dto.getOrderType();
		LocalDateTime now = LocalDateTime.now();
		List<Coupon> list = this.lambdaQuery().eq(Coupon::getUserId, userId)
			.eq(Coupon::getStatus, CouponStatus.USABLE.getCode())
			.le(Coupon::getBeginTime, now).ge(Coupon::getExpireTime, now).list();
		return list.stream()
			.peek(item -> item.setMaxDiscountMoney(JSONObject.parseObject(item.getCouponRule()).getJSONObject("discountRule").getInteger("amount")))
			.filter(filterRule -> {
				CouponRule couponRule = JSONObject.parseObject(filterRule.getCouponRule(), CouponRule.class);
				// 訂單類型限制
				if (couponRule.getUseLimit() == CouponUseLimit.商家.getType()) {
					if (OrderType.QRCode.getCode() != orderType) {
						return false;
					}
					List<String> userIds = Func.toStrList(couponRule.getUseRule());
					if (!userIds.contains(dto.getAssociateId())) {
						return false;
					}
				}
				// 優惠券類型
				DiscountRule discountRule = JSONObject.parseObject(couponRule.getDiscountRule(), DiscountRule.class);
				if (CouponCategory.滿減.getType() == filterRule.getCouponCategory()) {
					if (dto.getMoney().intValue() < discountRule.getBase()) {
						return false;
					}
				}
				if (CouponCategory.立減.getType() == filterRule.getCouponCategory()) {
					if (dto.getMoney().intValue() < discountRule.getAmount()) {
						return false;
					}
				}
				return true;
		})
		.sorted(Comparator.comparing(Coupon::getCouponRule)
		.thenComparing(Coupon::getExpireTime)).map(coupon -> {
				UserCouponListVO userCouponListVO = new UserCouponListVO();
				userCouponListVO.setCouponId(coupon.getId());
				userCouponListVO.setCouponName(coupon.getCouponName());
				userCouponListVO.setExpireTime(coupon.getExpireTime());
				userCouponListVO.setCouponCategory(coupon.getCouponCategory());
				userCouponListVO.setCouponLogo(coupon.getCouponLogo());
				userCouponListVO.setStatus(coupon.getStatus());
				CouponRule couponRule = JSONObject.parseObject(coupon.getCouponRule(), CouponRule.class);
				userCouponListVO.setUseLimit(couponRule.getUseLimit());
				userCouponListVO.setUseRule(couponRule.getUseRule());
				userCouponListVO.setDiscountExclusion(couponRule.getDiscountExclusion());
				userCouponListVO.setDiscountRule(couponRule.getDiscountRule());
				return userCouponListVO;
			}).collect(Collectors.toList());
	}

	@Override
	public UserCouponDetailVO getUserCouponDetail(Long userId, String couponId) {
		Coupon coupon = getUserCoupon(userId, couponId);
		if (Func.isEmpty(coupon)) {
			return null;
		}
		UserCouponDetailVO userCouponDetailVO = new UserCouponDetailVO();
		userCouponDetailVO.setCouponId(coupon.getId());
		userCouponDetailVO.setCouponName(coupon.getCouponName());
		userCouponDetailVO.setExpireTime(coupon.getExpireTime());
		userCouponDetailVO.setCouponCategory(coupon.getCouponCategory());
		userCouponDetailVO.setCouponLogo(coupon.getCouponLogo());
		userCouponDetailVO.setStatus(coupon.getStatus());
		CouponRule couponRule = JSONObject.parseObject(coupon.getCouponRule(), CouponRule.class);
		userCouponDetailVO.setUseLimit(couponRule.getUseLimit());
		userCouponDetailVO.setUseRule(couponRule.getUseRule());
		userCouponDetailVO.setDiscountExclusion(couponRule.getDiscountExclusion());
		CouponTemplate couponTemplate = couponTemplateService.getCouponTemplate(coupon.getTemplateId());
		userCouponDetailVO.setBeginTime(coupon.getBeginTime());
		userCouponDetailVO.setCouponCode(coupon.getCouponCode());
		userCouponDetailVO.setUseDesc(couponTemplate.getUseDesc());
		userCouponDetailVO.setAttentionDesc(couponTemplate.getAttentionDesc());
		return userCouponDetailVO;
	}

	@Override
	public void handlingExpiredCoupons() {
		LocalDateTime now = LocalDateTime.now();
		List<Coupon> list = this.lambdaQuery().eq(Coupon::getStatus, CouponStatus.USABLE.getCode()).le(Coupon::getExpireTime, now).list();
		list.forEach(item -> {
			this.lambdaUpdate().eq(Coupon::getId, item.getId()).eq(Coupon::getStatus, CouponStatus.USABLE.getCode())
				.set(Coupon::getStatus, CouponStatus.EXPIRED.getCode())
				.set(Coupon::getUpdateTime, LocalDateTime.now())
				.update();
		});
	}
}
