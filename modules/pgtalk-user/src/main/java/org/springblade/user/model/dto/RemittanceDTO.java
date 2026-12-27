package org.springblade.user.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 汇款
 *
 * @author Tyd
 * @date 2021/01/28 15:13
 */
@ApiModel
@Data
public class RemittanceDTO implements Serializable {

    @ApiModelProperty("银行名称")
    private String bankName;

    @ApiModelProperty("账户")
    private String account;

    @ApiModelProperty("收款人")
    private String payee;

    @ApiModelProperty("金額")
    private BigDecimal money;

    @ApiModelProperty("银行ID")
    private Long bankId;
}
