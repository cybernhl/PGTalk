package org.springblade.third.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * im授权
 *
 * @author Tyd
 * @date 2020/2/20 17:12
 */
@Data
public class LoginAuthDTO implements Serializable {

    @ApiModelProperty(value = "區號")
    private String areaCode;

    @ApiModelProperty(value = "手機號")
    private String phone;

    @ApiModelProperty(value = "密碼")
    private String password;

    @ApiModelProperty(value = "授權")
    private ImAuthDTO auth;
}
