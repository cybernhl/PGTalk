package org.springblade.finance.model.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.Value;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.nio.channels.Channel;

/**
 * @author Tyd
 * @date 2021/09/07 16:20
 */
@Accessors(chain = true)
@Data
@ApiModel("PT活动")
public class BusinessActivityVO {

	@ApiModelProperty(value = "0 不参与活动 1 参与活动")
	private Integer status;

	@ApiModelProperty(value = "PT占比", example = "20")
	private Integer ptProportion;

	@ApiModelProperty(value = "Pt余额", example = "891")
	private BigDecimal ptMoney;

}
