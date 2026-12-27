package org.springblade.im.finance.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Tyd
 * @date 2021/09/23 9:49
 */
@Data
@ApiModel(value = "WalletHistoryReportDTO对象", description = "消费储值报表")
public class WalletHistoryReportDTO {

	@ApiModelProperty(value = "註冊時間起始")
	private String registerStartTime;

	@ApiModelProperty(value = "註冊時間截止")
	private String registerEndTime;

	@ApiModelProperty(value = "搜尋時段起始")
	private String startTime;

	@ApiModelProperty(value = "搜尋時段截止")
	private String endTime;

	@ApiModelProperty(value = "最小儲值金額")
	private BigDecimal minRechargeAmount;

	@ApiModelProperty(value = "最小消費金額")
	private BigDecimal minConsumerAmount;

	@ApiModelProperty(value = "排除推薦人ID", example = "24603,21912")
	private String excludeRecommendUserIds;

}
