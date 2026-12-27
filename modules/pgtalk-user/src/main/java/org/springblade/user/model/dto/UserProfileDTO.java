package org.springblade.user.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Tyd
 * @date 2021/06/11 14:17
 */
@Data
@ApiModel
public class UserProfileDTO {
	@ApiModelProperty(value = "昵称")
	private String nickName;
	@ApiModelProperty(value = "城市")
	private String city;
	@ApiModelProperty(value = "省份")
	private String province;
	@ApiModelProperty(value = "姓名")
	private String name;
	@ApiModelProperty(value = "签名")
	private String sign;
	@ApiModelProperty(value = "性别")
	private String sex;
	@ApiModelProperty(value = "街道")
	private String district;
	@ApiModelProperty(value = "设备")
	private int device;
	@ApiModelProperty(value = "邮箱")
	private String mail;
	@ApiModelProperty(value = "编码")
	private String phoneCode;
}
