package org.springblade.user.model.dto;

import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 登录实体
 * @author Tyd
 * @date 2021/06/11 10:27
 */
@Data
@ApiModel
public class LoginDTO {
	@ApiModelProperty(value = "手机号")
	private String mobile;
	@ApiModelProperty(value = "密码")
	private String pwd;
	@ApiModelProperty( value = "版本号")
	private String versionType;
	@ApiModelProperty( value = "设备 1 android 2 ios", example = "1")
	private Integer device;
	@ApiModelProperty( value = "设备唯一标识")
	private String UUID;
	@ApiModelProperty(value = "区号")
	private String nationalCode;
	@ApiModelProperty(value = "语言")
	private String lang;
}
