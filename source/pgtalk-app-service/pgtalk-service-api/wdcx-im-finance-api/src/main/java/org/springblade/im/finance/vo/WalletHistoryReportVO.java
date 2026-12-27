package org.springblade.im.finance.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @author Tyd
 * @date 2021/09/23 9:54
 */

@Accessors(chain = true)
@Data
@ApiModel(value = "WalletHistoryReportVO对象", description = "消费储值报表")
public class WalletHistoryReportVO {

	@ApiModelProperty(value = "用戶ID")
	private Long userId;

	@ApiModelProperty(value = "推薦人ID")
	private Long recommandUserId = 0L;

	@ApiModelProperty(value = "註冊時間")
	private String registerTime;

	@ApiModelProperty(value = "儲值金額")
	private BigDecimal rechargeAmount = BigDecimal.ZERO;

	@ApiModelProperty(value = "消費金額")
	private BigDecimal consumerAmount = BigDecimal.ZERO;
}
