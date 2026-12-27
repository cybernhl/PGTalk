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
public class ThirdActivityExpenditureDTO implements Serializable {

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("金额")
    private BigDecimal amount;

    @ApiModelProperty("交易订单号")
    private String transactionId;

    @ApiModelProperty("备注")
    private String remark;
}
