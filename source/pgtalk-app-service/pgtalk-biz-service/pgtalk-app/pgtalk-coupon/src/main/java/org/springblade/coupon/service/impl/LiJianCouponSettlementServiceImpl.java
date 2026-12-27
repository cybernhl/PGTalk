package org.springblade.coupon.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springblade.coupon.dto.SettlementInfo;
import org.springblade.coupon.enums.CouponCategory;
import org.springblade.coupon.service.CouponSettlementService;
import org.springblade.coupon.vo.DiscountRule;
import org.springblade.coupon.vo.SettlementResult;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 立減優惠結算
 *
 * @author Tyd
 * @date 2022/02/16 16:33
 */
@Slf4j
@Service
public class LiJianCouponSettlementServiceImpl implements CouponSettlementService {


	@Override
	public CouponCategory getCouponCategory() {
		return CouponCategory.立減;
	}

	@Override
	public SettlementResult computeCouponRule(SettlementInfo settle) {
		DiscountRule discountRule = convertDiscountRule(settle);
		BigDecimal money = settle.getOrderMoney();
		BigDecimal discountMoney = new BigDecimal(discountRule.getAmount().toString());
		BigDecimal settlementMoney = MoneyFormatUtils.sub(money, discountMoney, 0);
		if (settlementMoney.compareTo(BigDecimal.ZERO) < 0) {
			settlementMoney = BigDecimal.ZERO;
			discountMoney = money;
		}
		return new SettlementResult()
			.setCouponId(settle.getCouponId())
			.setOrderMoney(money)
			.setCouponDiscountMoney(discountMoney)
			.setIsUseWithOtherOffers(isUseWithOtherOffers(settle))
			.setSettlementMoney(settlementMoney);
	}
}
