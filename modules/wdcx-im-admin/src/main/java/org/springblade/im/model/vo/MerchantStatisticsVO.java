package org.springblade.im.model.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.json.BigDecimalToStringSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商家统计详情
 *
 * @author Tyd
 * @date 2020/08/03 16:38
 */
@Data
@ApiModel(description = "商家统计详情")
public class MerchantStatisticsVO implements Serializable {

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("今日结算")
	private BigDecimal withdrawMoney;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("今日收入")
	private BigDecimal todayTotalIncome;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("今日支入")
	private BigDecimal todayTotalExpenses;
}
