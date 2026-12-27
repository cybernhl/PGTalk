package org.springblade.im.finance.dto;

import lombok.Data;
import lombok.experimental.Accessors;
import org.springblade.im.finance.bo.DiscountActivityPayBO;
import org.springblade.im.finance.enums.MoneyTypeEnum;

import java.io.Serializable;

/**
 * 折扣优惠交易实体
 *
 * @author Tyd
 * @date 2021/09/24 15:10
 */
@Data
@Accessors(chain = true)
public class DiscountDealsTransactionDTO implements Serializable {

	private Long userId;

	private Long businessId;

	private String transactionId;

	private DiscountActivityPayBO discountActivityPayBO;

	private MoneyTypeEnum moneyType;
}
