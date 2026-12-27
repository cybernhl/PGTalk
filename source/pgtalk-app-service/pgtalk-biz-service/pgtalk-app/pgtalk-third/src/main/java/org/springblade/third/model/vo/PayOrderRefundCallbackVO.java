package org.springblade.third.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单退款回调VO
 *
 * @author Tyd
 * @date 2020/08/25 15:35
 */
@Data
public class PayOrderRefundCallbackVO implements Serializable {
	@ApiModelProperty(value = "用戶退款金額")
    private BigDecimal refundFee;
	@ApiModelProperty(value = "用戶退款PT金額")
	private BigDecimal refundPtFee;
	@ApiModelProperty(value = "訂單總金額")
    private BigDecimal totalFee;
	@ApiModelProperty(value = "用戶實付金額")
	private BigDecimal realFee;

    private String refundState;

    private String refundDesc;

    private String refundId;

    private String mchId;

    private String outTradeNo;

    private String transactionId;

    private String notifyUrl;

    private String outRefundNo;

}
