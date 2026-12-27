package org.springblade.activity.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 用户兑换DTO
 *
 * @author Tyd
 * @date 2020/09/18 16:53
 */
@Data
public class UserPrizeExchangeDTO implements Serializable {

    @ApiModelProperty(value = "用户id")
    private Long userId;
    @ApiModelProperty(value = "奖品編號")
    private Long prizeId;
    @ApiModelProperty(value = "聯係人")
    private String contactPerson;
    @ApiModelProperty(value = "聯係電話")
    private String contactNumber;
    @ApiModelProperty(value = "用户备注")
    private String userRemark;
    @ApiModelProperty(value = "支付密码")
    private String payPwd;
}
