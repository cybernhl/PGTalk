package org.springblade.live.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 獎金池獎品
 *
 * @author Tyd
 * @date 2022-11-14 18:44
 */
@Data
public class BonusPoolPrizeVO implements Serializable {

	@ApiModelProperty("最小區間")
	private Integer minInterval;

	@ApiModelProperty("最大區間")
	private Integer maxInterval;

	@ApiModelProperty("獎品")
	private List<Prize> prize;

	@Data
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Prize {

		@ApiModelProperty(value = "獎品類型 0 普通回饋 1 大贏家 -1 未中獎")
		private Integer prizeType;

		@ApiModelProperty(value = "回饋倍數")
		private BigDecimal repayMultiple;

		@ApiModelProperty(value = "概率")
		private BigDecimal probability;

		@ApiModelProperty(value = "動畫")
		private String animation;

		@ApiModelProperty(value = "回饋金額")
		private BigDecimal repayAmount;
	}
}
