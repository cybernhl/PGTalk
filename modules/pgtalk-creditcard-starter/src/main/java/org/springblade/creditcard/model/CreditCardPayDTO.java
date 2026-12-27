package org.springblade.creditcard.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.im.user.dto.UserCreditCardDTO;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 信用卡
 *
 * @author Tyd
 * @date 2021/02/20 17:45
 */
@Data
public class CreditCardPayDTO implements Serializable {

    @ApiModelProperty("商家id")
    private Long businessId;

    @ApiModelProperty("金额")
    private BigDecimal amount;

	@ApiModelProperty("信用卡ID")
	private Long creditCardId;

	@ApiModelProperty("订单号")
	private String orderNo;

	@ApiModelProperty("使用pt 默認為0")
	private Integer usePt = 0;

	@ApiModelProperty("銀行id")
	private Long bankId;

	@ApiModelProperty(value = "产品记录Id")
	private Long productId;

	@ApiModelProperty(value = "应用类型 0 APP 1 WEB")
	private Integer appType = 0;

	@ApiModelProperty("商家ID")
	private String appId;

	@ApiModelProperty("優惠券ID")
	private String couponId;

	@ApiModelProperty("用戶信用卡信息")
	private UserCreditCardDTO userCreditCard;

	@ApiModelProperty("信用卡信息")
	private String creditCard;
}
