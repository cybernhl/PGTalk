package org.springblade.third.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 第三方授權
 *
 * @author Tyd
 * @date 2020/09/11 15:04
 */
@Data
public class ThirdAuthDTO implements Serializable {

    @ApiModelProperty(value = "應用ID")
    private String appId;

    @ApiModelProperty(value = "授權碼")
    private String authCode;

    @ApiModelProperty(value = "私鑰")
    private String secretKey;

    @ApiModelProperty(value = "憑證")
    @JsonProperty("access_token")
    private String accessToken;

    @ApiModelProperty(value = "用户ID")
    private String uid;

    @ApiModelProperty(value = "刷新憑證")
    @JsonProperty("refresh_token")
    private String refreshToken;

    @ApiModelProperty(value = "账号")
    private String userName;

    @ApiModelProperty(value = "密码")
    private String password;

    @ApiModelProperty(value = "授权类型 password authorization_code")
    private String grantType;
}
