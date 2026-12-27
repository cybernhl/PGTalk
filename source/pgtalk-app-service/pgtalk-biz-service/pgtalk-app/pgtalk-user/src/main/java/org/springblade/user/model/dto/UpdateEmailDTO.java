package org.springblade.user.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Tyd
 * @date 2021/07/26 16:17
 */
@Data
@ApiModel("设定Email")
public class UpdateEmailDTO {

	@ApiModelProperty(value = "Email")
	private String mail;
	@ApiModelProperty(value = "手機條碼載具")
	private String phoneCode;
}
