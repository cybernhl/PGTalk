package org.springblade.live.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springblade.im.finance.entity.ExtendData;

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
public class LiveWithdrawDTO implements Serializable {

    @ApiModelProperty(value = "类型 0 到账PGP 1 到账银行卡")
    private Integer payType;

    @ApiModelProperty(value = "数量", example = "1")
    private BigDecimal amount;

    @ApiModelProperty(value = "支付密码", example = "123123")
    private String payPwd;

    @ApiModelProperty(value = "银行信息")
    private ExtendData extendData;

    @ApiModelProperty(value = "提现类型 0 直播 1 声聊")
    private Integer withdrawType;
}
