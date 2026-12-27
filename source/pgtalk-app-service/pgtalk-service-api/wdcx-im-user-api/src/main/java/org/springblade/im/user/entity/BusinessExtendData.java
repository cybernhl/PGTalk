package org.springblade.im.user.entity;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 商家扩展数据
 *
 * @author Tyd
 * @date 2020/3/18 10:30
 */
@Data
public class BusinessExtendData implements Serializable {

	@ApiModelProperty("银行名称")
	private String bankName;

	@ApiModelProperty("银行支行")
	private String bankBranch;

	@ApiModelProperty("账户")
	private String account;

	@ApiModelProperty("收款人")
	private String payee;
}
