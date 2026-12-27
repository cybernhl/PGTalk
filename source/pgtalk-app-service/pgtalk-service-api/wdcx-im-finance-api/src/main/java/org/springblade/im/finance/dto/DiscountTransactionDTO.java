package org.springblade.im.finance.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.enums.OrderType;
import org.springblade.im.finance.enums.MoneyTypeEnum;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 交易DTO
 *
 * @author Tyd
 * @date 2021/06/16 10:00
 */
@Data
public class DiscountTransactionDTO implements Serializable {

	@ApiModelProperty("用戶ID")
	private Long userId;

	@ApiModelProperty("對方ID")
	private Long destId;

	@ApiModelProperty("來源方交易類型")
	private Integer fromMoneyType;

	@ApiModelProperty("目標方交易類型")
	private Integer destMoneyType;

	@ApiModelProperty("來源方資金類型")
	private Integer fromWalletType;

	@ApiModelProperty("來源方資金類型")
	private Integer destWalletType;

	@ApiModelProperty("備註內容")
	private String content;

	@ApiModelProperty("關聯ID")
	private String recordId;

	@ApiModelProperty("是否為信用卡")
	private Boolean isCreditCard;

	@ApiModelProperty("订单金额")
	private BigDecimal amount;

	@ApiModelProperty("實付金額")
	private BigDecimal realMoney;

	@ApiModelProperty("用户折扣后支付金额")
	private BigDecimal userPayAfterDiscount;

	@ApiModelProperty("抵扣金額")
	private BigDecimal discountMoney;

	@ApiModelProperty("PT抵扣金額")
	private BigDecimal ptDiscountMoney;

	@ApiModelProperty("公司承担优惠金额")
	private BigDecimal companyBearMoney;

	@ApiModelProperty("公司承担pt抵扣的金额")
	private BigDecimal ptCompanyBearMoney;

	@ApiModelProperty("优惠券ID")
	private String couponId;

	@ApiModelProperty("PT交易類型")
	private Integer ptMoneyType = MoneyTypeEnum.掃碼付PT數量給商家.getCode();

	@ApiModelProperty("訂單類型")
	private Integer orderType = OrderType.QRCode.getCode();
}
