package org.springblade.coupon.service;

import com.alibaba.fastjson.JSON;
import org.springblade.coupon.dto.SettlementInfo;
import org.springblade.coupon.enums.CouponCategory;
import org.springblade.coupon.vo.DiscountRule;
import org.springblade.coupon.vo.SettlementResult;

/**
 * 优惠券模板规则处理器接口定义
 */

public interface CouponSettlementService {

	/**
	 * 優惠券分類
	 * @return
	 */
	CouponCategory getCouponCategory();

	/**
	 * 結算
	 * @param settle
	 * @return
	 */
	SettlementResult computeCouponRule(SettlementInfo settle);

	/**
	 * 轉換規則
	 * @param settle
	 * @return
	 */
	default DiscountRule convertDiscountRule(SettlementInfo settle) {
		return JSON.parseObject(settle.getCouponTemplateInfo().getDiscountRule(), DiscountRule.class);
	}

	/**
	 * 是否可以與其他優惠一起使用
	 * @param settle
	 * @return
	 */
	default Boolean isUseWithOtherOffers(SettlementInfo settle) {
		return settle.getCouponTemplateInfo().getDiscountExclusion() != 0;
	}
}
