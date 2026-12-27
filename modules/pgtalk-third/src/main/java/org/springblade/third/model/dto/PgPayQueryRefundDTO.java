package org.springblade.third.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * PG支付查询退款DTO
 *
 * @author Tyd
 * @date 2020/08/21 10:42
 */
@Data
public class PgPayQueryRefundDTO implements Serializable {

    @ApiModelProperty("商户号")
    private String mchId;

    @ApiModelProperty("平台订单号")
    private String transactionId;

    @ApiModelProperty("商户订单号")
    private String outTradeNo;

    @ApiModelProperty("商户退款订单号")
    private String outRefundNo;

    @ApiModelProperty("平台退款")
    private String refundId;

}
