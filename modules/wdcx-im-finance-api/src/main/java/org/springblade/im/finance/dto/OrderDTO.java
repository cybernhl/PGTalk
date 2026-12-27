package org.springblade.im.finance.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 订单DTO
 *
 * @author Tyd
 * @date 2020/3/12 15:12
 */
@Data
@NoArgsConstructor
public class OrderDTO implements Serializable {

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty(value = "货币", allowableValues = "HKT,VTT", example = "HKT")
    private String currency;

    @ApiModelProperty(value = "类型", allowableValues = "jz,fbs", example = "jz")
    private String type;

    @ApiModelProperty(value = "提现支付方式 0 银行卡 3 PGP", example = "0")
    private Integer payType = 0;

    @ApiModelProperty(value = "数量", example = "1")
    private BigDecimal amount;

    @ApiModelProperty(value = "支付密码", example = "123123")
    private String payPwd;

    @ApiModelProperty(value = "验证码", example = "123123")
    private String code;
}
