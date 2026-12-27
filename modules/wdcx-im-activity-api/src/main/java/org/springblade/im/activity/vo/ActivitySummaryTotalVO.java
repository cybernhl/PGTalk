package org.springblade.im.activity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Tyd
 * @date 2021/05/10 11:20
 */
@Data
@ApiModel(value = "ActivitySummaryTotalVO对象", description = "奖励数汇总")
public class ActivitySummaryTotalVO {

	@ApiModelProperty(value = "今日已發放獎勵數（PGP）")
	private BigDecimal todayMoney;

	@ApiModelProperty(value = "本月已發放獎勵數（PGP）")
	private BigDecimal monthMoney;

	@ApiModelProperty(value = "活動已發放獎勵總數（PGP）")
	private BigDecimal totalMoney;


}
