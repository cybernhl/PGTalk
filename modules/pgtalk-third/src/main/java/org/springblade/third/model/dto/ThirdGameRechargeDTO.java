package org.springblade.third.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 第三方活动支出
 *
 * @author Tyd
 * @date 2020/08/13 16:32
 */
@Data
public class ThirdGameRechargeDTO implements Serializable {

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("充值金额")
    private BigDecimal money;

    @ApiModelProperty("支付PGP金额")
    private BigDecimal amount;

    @ApiModelProperty("手续费")
    private BigDecimal handlingFee;

    @ApiModelProperty("最终支付PGP金额")
    private BigDecimal realAmount;

    @ApiModelProperty("交易订单号")
    private String transactionId;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("商户ID")
    private String mchId;
}
