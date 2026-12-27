package org.springblade.user.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 注册实体
 *
 * @author Tyd
 * @date 2021/06/11 11:50
 */
@Data
@ApiModel("注册")
public class RegisterDTO {

	@ApiModelProperty(value = "手机号")
	private String mobile;
	@ApiModelProperty(value = "密码")
	private String pwd;
	@ApiModelProperty(value = "昵称")
	private String name;
	@ApiModelProperty(value = "头像")
	private String headUrl;
	@ApiModelProperty(value = "推荐用户id", example = "1111")
	private Long recommandUserId;
	@ApiModelProperty(value = "区号")
	private String nationalCode;
	@ApiModelProperty(value = "支付密码")
	private String payPwd;
	@ApiModelProperty(value = "性别")
	private String sex;
	@ApiModelProperty(value = "验证码")
	private String validateNum;
	@ApiModelProperty(value = "推荐人", example = "1111")
	private String referrer;
	@ApiModelProperty(value = "新推荐用户id", example = "1111")
	private Long recommendUserId;
}
