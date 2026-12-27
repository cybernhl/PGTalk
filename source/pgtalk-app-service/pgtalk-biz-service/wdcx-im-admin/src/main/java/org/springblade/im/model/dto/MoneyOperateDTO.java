package org.springblade.im.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 资金操作
 *
 * @author Tyd
 * @date 2020/07/29 10:19
 */
@Data
@ApiModel(value = "MoneyOperateDTO对象", description = "资金操作")
public class MoneyOperateDTO implements Serializable {

	@NotNull(message = "用戶ID不能為空")
	@ApiModelProperty("用户id")
	private Long userId;

	@NotNull(message = "數量不能為空")
	@DecimalMin(value = "0", message = "點數必須大於0", inclusive = false)
	@ApiModelProperty("数量")
	private BigDecimal amount;

	@ApiModelProperty("备注")
	private String remark;

	@ApiModelProperty("IP地址")
	private String ipAddress;

	@NotNull(message = "類型不能為空")
	@ApiModelProperty("1 加/ -1 扣")
	private Integer moneyDirect;

	@ApiModelProperty("0 普通账户 1 直播账户 2 商家账户")
	private Integer walletAccountType = 0;
}
