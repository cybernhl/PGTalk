package org.springblade.finance.model.bo;

import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;

/**
 * @author Tyd
 * @date 2021/09/02 15:59
 */
@Data
@Accessors(chain = true)
public class PtActivityBO {

	/**
	 * PT抵扣活動ID
	 */
	private Long ptDiscountId;

	/**
	 * 用户实际支付金额
	 */
	private BigDecimal realMoney = BigDecimal.ZERO;
	/**
	 * 用户折扣PT金额
	 */
	private BigDecimal ptDiscountMoney = BigDecimal.ZERO;
	/**
	 * 商家承担
	 */
	private BigDecimal ptCompanyBearMoney = BigDecimal.ZERO;
	/**
	 * 平台承担
	 */
	private BigDecimal ptMerchantBearMoney = BigDecimal.ZERO;
}
