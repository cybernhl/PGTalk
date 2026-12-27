package org.springblade.im.activity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author Tyd
 * @date 2021/05/10 10:49
 */
@Data
@ApiModel(value = "TalkMoneyActivitySummary对象", description = "奖励汇总")
public class TalkMoneyActivitySummaryVO {

	@ApiModelProperty(value = "用户Id")
	private Long userId;
	@ApiModelProperty(value = "今日獲得獎勵")
	private BigDecimal dayMoney;
	@ApiModelProperty(value = "本月獲得獎勵")
	private BigDecimal monthMoney;
	@ApiModelProperty(value = "已獲得獎勵總數")
	private BigDecimal total;
	@ApiModelProperty(value = "首次獲得獎勵時間")
	private LocalDateTime firstTime;
	@ApiModelProperty(value = "最後獲得獎勵時間")
	private LocalDateTime lastTime;
}
