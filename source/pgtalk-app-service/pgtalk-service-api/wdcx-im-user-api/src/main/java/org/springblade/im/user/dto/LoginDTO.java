package org.springblade.im.user.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 登录
 *
 * @author Tyd
 * @date 2020/07/15 15:06
 */
@Data
public class LoginDTO implements Serializable {

	@ApiModelProperty("区号")
	private String nationalCode;

	@ApiModelProperty("账号")
	private String account;

	@ApiModelProperty("密码")
	private String password;

	@ApiModelProperty("设备唯一标识")
	private String uuid;

	@ApiModelProperty("设备标识")
	private Integer device;

	@ApiModelProperty("用户类型 merchant 商家 live_agent 直播代理")
	private String userType;

	@ApiModelProperty("语言")
	private String lang;
}
