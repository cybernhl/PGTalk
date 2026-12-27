package org.springblade.finance.model.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * @author Tyd
 * @date 2021/06/22 17:56
 */
@Data
@ApiModel("鑽石產品")
public class DiamondProductDTO {

	@ApiModelProperty(value = "對應系統 1 安卓 2 ios 3 web", required = true)
	@Min(1)
	@NotNull
	private Integer appType;

	@ApiModelProperty(value = "是否查询金额, 0： 不查询 1 查询， 不传默认为 0")
	private Integer showMoney;

}
