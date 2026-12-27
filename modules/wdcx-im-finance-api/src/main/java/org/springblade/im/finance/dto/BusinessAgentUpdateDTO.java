package org.springblade.im.finance.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 店家修改模型
 *
 * @author Tyd
 * @date 2021/09/02 9:26
 */
@Data
@ApiModel("店家修改模型")
public class BusinessAgentUpdateDTO {


	/**
	 * 店家ID
	 */
	@ApiModelProperty(value = "店家ID")
	private Long id;

	/**
	 * 店家名稱
	 */
	@ApiModelProperty(value = "店家名稱")
	private String nickName;

	/**
	 * 登入密碼
	 */
	@ApiModelProperty(value = "登入密碼")
	private String pwd;

	/**
	 * 确认登入密碼
	 */
	@ApiModelProperty(value = "确认登入密碼")
	private String confirmPwd;

	/**
	 * 安全密碼
	 */
	@ApiModelProperty(value = "安全密碼")
	private String payPwd;

	/**
	 * 确认安全密碼
	 */
	@ApiModelProperty(value = "确认安全密碼")
	private String confirmPayPwd;

}
