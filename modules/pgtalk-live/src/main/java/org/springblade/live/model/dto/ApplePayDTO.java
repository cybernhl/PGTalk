package org.springblade.live.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 苹果支付
 *
 * @author Tyd
 * @date 2020/6/9 10:24
 */
@Data
public class ApplePayDTO implements Serializable {

    @ApiModelProperty("苹果支付凭证")
    private String payload;

    @ApiModelProperty("苹果支付单号")
    private String transactionId;

    @ApiModelProperty("平台支付单号")
    private String platformOrderId;

    @ApiModelProperty("用户id")
    private Long userId;
}
