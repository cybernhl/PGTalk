package org.springblade.user.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 生物密码
 *
 * @author Tyd
 * @date 2021/03/22 15:43
 */
@ApiModel
@Data
public class BioCodeDTO implements Serializable {

    @ApiModelProperty("唯一标识")
    private String uniqueId;
    @ApiModelProperty("支付密码(MD5)")
    private String payPwd;
    @ApiModelProperty("校验码 MD5(支付密码(转大写)+@@+唯一标识+@@+用户id)")
    private String checkCode;
}
