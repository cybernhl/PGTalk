package org.springblade.third.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单回调VO
 *
 * @author Tyd
 * @date 2020/08/25 15:35
 */
@Data
public class PayOrderCallbackVO implements Serializable {

    private String payer;

    private BigDecimal amount;

    private BigDecimal payFee;

    private BigDecimal total;

    private String tradeState;

    private String tradeStateDesc;

    private String mchId;

    private String outTradeNo;

    private String transactionId;

    private String description;

    private String notifyUrl;

    private String attach;

    private String expireTime;

    private String payTime;

	@ApiModelProperty(value = "支付方式 0 PGP 1 信用卡")
	private Integer payType;

	@ApiModelProperty(value = "用戶實際支付")
	private BigDecimal realMoney;

	@ApiModelProperty(value = "折扣金额")
	private BigDecimal discount;

	@ApiModelProperty(value = "PT折扣金额")
	private BigDecimal ptDiscountMoney;
}
