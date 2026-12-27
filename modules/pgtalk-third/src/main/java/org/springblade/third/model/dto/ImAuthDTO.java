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
public class ImAuthDTO implements Serializable {

    @ApiModelProperty(value = "應用ID")
    private String appId;

    @ApiModelProperty(value = "檢核碼")
    private String state;

    @ApiModelProperty(value = "重定向URL")
    private String redirectUrl;

    @ApiModelProperty(value = "应用类型 APP WEB")
    private String appType;

    @ApiModelProperty(value = "用戶ID", hidden = true)
    private Long userId;

}
