package org.springblade.live.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 主播
 *
 * @author Tyd
 * @date 2021/01/16 17:18
 */
@Data
public class LiveWithdrawSearchDTO implements Serializable {

    @ApiModelProperty(value = "结账类型 0 转账到PGP 1 转账到银行卡", required = true)
    private Integer payType;

    @ApiModelProperty(value = "页码")
    private Integer pageNo;

    @ApiModelProperty(value = "条数")
    private Integer pageSize;

    @ApiModelProperty(value = "提现类型 0 直播 1 声聊")
    private Integer withdrawType;
}
