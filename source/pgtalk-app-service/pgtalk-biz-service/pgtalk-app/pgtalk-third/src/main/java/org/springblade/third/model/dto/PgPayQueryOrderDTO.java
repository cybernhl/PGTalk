package org.springblade.third.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * PG支付查询订单
 *
 * @author Tyd
 * @date 2020/08/21 10:42
 */
@Data
public class PgPayQueryOrderDTO implements Serializable {

    @ApiModelProperty("商户号")
    private String mchId;

    @ApiModelProperty("平台订单号")
    private String transactionId;

    @ApiModelProperty("商户订单号")
    private String outTradeNo;

}
