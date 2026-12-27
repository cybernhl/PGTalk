package org.springblade.im.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 转账
 *
 * @author Tyd
 * @date 2020/07/29 10:19
 */
@Data
@ApiModel(value = "TransferDTO对象", description = "转账")
public class TransferDTO implements Serializable {

	@ApiModelProperty(value = "用户id", hidden = true)
	private Long userId;

	@NotNull(message = "转账用户ID不能为空")
	@ApiModelProperty("对方id")
	private Long destId;

	@NotNull(message = "数量不能为空")
	@DecimalMin(value = "0", message = "点数必须大于0", inclusive = false)
	@ApiModelProperty("数量")
	private BigDecimal amount;

	@ApiModelProperty("备注")
	private String remark;

	@ApiModelProperty("支付密码")
	private String payPwd;
}
