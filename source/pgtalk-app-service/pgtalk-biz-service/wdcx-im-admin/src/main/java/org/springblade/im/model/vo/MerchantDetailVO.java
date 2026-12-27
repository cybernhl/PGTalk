package org.springblade.im.model.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.json.BigDecimalToStringSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商家详情
 *
 * @author Tyd
 * @date 2020/08/03 16:38
 */
@Data
@ApiModel(description = "商家详情")
public class MerchantDetailVO implements Serializable {

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("余额")
	private BigDecimal money;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("总收入")
	private BigDecimal totalIncome;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("总支入")
	private BigDecimal totalExpenses;
}
