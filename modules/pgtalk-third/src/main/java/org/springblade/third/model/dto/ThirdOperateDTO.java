package org.springblade.third.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 第三方操作请求
 *
 * @author Tyd
 * @date 2021/03/03 16:59
 */
@Data
public class ThirdOperateDTO implements Serializable {

    @ApiModelProperty("綁定賬號")
    private String account;

    @ApiModelProperty("綁定碼")
    private String authCode;

    @ApiModelProperty("交易密码")
    private String payPassword;

    @ApiModelProperty("充值金额")
    private BigDecimal amount;
}
