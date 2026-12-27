package org.springblade.third.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * PG支付退款DTO
 *
 * @author Tyd
 * @date 2020/08/21 10:42
 */
@Data
public class PgPayRefundDTO implements Serializable {

    @ApiModelProperty("商户号")
    private String mchId;

    @ApiModelProperty("平台订单号")
    private String transactionId;

    @ApiModelProperty("商户订单号")
    private String outTradeNo;

    @ApiModelProperty("商户退款订单号")
    private String outRefundNo;

    @ApiModelProperty("通知地址")
    private String notifyUrl;

    @ApiModelProperty("退款金额")
    private BigDecimal refundFee;

    @ApiModelProperty("退款原因")
    private String refundDesc;
}
