package org.springblade.im.finance.bo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * 优惠抵扣活动
 *
 * @author Tyd
 * @date 2021/09/11 14:41
 */
@Data
@Accessors(chain = true)
public class DiscountActivityPayBO {

	/**
	 * 订单金额
	 */
	private BigDecimal amount = BigDecimal.ZERO;
	/**
	 * 用户优惠券折扣后支付金额
	 */
	private BigDecimal userPayAfterCouponDiscount = BigDecimal.ZERO;
	/**
	 * 用户优惠券折扣金额
	 */
	private BigDecimal couponDiscountMoney = BigDecimal.ZERO;
	/**
	 * 商家优惠券折扣后到账
	 */
	private BigDecimal merchantMoneyAfterCouponDiscount = BigDecimal.ZERO;
	/**
	 * 用户折扣后支付金额
	 */
	private BigDecimal userPayAfterDiscount = BigDecimal.ZERO;
	/**
	 * 用户折扣金额
	 */
	private BigDecimal discountMoney = BigDecimal.ZERO;
	/**
	 * 商家承担
	 */
	private BigDecimal merchantBearMoney = BigDecimal.ZERO;
	/**
	 * 公司承担
	 */
	private BigDecimal companyBearMoney = BigDecimal.ZERO;
	/**
	 * 商家折扣后到账
	 */
	private BigDecimal merchantMoneyAfterDiscount = BigDecimal.ZERO;
	/**
	 * 用户实际支付金额
	 */
	private BigDecimal realMoney = BigDecimal.ZERO;
	/**
	 * 用户折扣PT金额
	 */
	private BigDecimal ptDiscountMoney = BigDecimal.ZERO;
	/**
	 * pt抵扣商家承担
	 */
	private BigDecimal ptCompanyBearMoney = BigDecimal.ZERO;
	/**
	 * pt抵扣平台承担
	 */
	private BigDecimal ptMerchantBearMoney = BigDecimal.ZERO;

	/**
	 * 優惠券ID
	 */
	private String couponId;

	/**
	 * 商家活動ID
	 */
	private Long merchantDiscountId = 0L;

	/**
	 * PT抵扣活動ID
	 */
	private Long ptDiscountId = 0L;
}
