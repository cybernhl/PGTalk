package org.springblade.im.user.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Tyd
 * @date 2021/07/15 14:18
 */
@ApiModel(value = "身份证")
@Data
public class UserIdCardAuthDTO {
	@ApiModelProperty("用户id")
	private Long userId;
	@ApiModelProperty("姓名")
	private String realName;
	@ApiModelProperty("证件号码")
	private String cardNo;
	@ApiModelProperty("正面照")
	private String frontUrl;
}
