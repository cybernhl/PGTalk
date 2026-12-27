package org.springblade.finance.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 消费退款
 *
 * @author Tyd
 * @date 2021/03/19 17:59
 */
@Data
public class ConsumptionRefundDTO implements Serializable {

    @ApiModelProperty("订单号")
    private String transactionId;

    @ApiModelProperty("支付密码")
    private String payPwd;

    @ApiModelProperty("备注")
    private String remark;
}
