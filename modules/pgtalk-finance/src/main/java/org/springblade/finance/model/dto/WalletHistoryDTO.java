package org.springblade.finance.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * @author Tyd
 * @date 2021/06/23 16:31
 */
@Data
@ApiModel
public class WalletHistoryDTO {

	@ApiModelProperty(value = "分页", required = true)
	@NotNull
	private Integer pageNo;

	@ApiModelProperty(value = "钱包类型", required = true)
	private Integer walletType;
}
