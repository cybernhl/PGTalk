package org.springblade.activity.model.game.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 獎勵內容
 *
 * @author Tyd
 * @date 2022-11-01 16:04
 */
@Data
@Accessors(chain = true)
public class RewardInfo implements Serializable {

	@ApiModelProperty("獎品名")
	private String prizeName;

	@ApiModelProperty("貨幣類型")
	private Integer currencyType;

	@ExcelProperty("數量")
	private BigDecimal amount;

	@ApiModelProperty("概率")
	private BigDecimal probability;
}
