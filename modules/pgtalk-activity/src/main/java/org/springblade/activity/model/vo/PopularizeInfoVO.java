package org.springblade.activity.model.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Tyd
 * @date 2021/06/03 14:45
 */
@Data
@ApiModel
public class PopularizeInfoVO {
	@ApiModelProperty("加入狀態 0 ： 未加入 1： 已加入")
	private int state;
	@ApiModelProperty("直接推薦人數")
	private int popularizeCount;
	@ApiModelProperty("本月推薦人數")
	private int monthPopularizeCount;
	@ApiModelProperty("預期可領獎金")
	private BigDecimal maxReward = BigDecimal.ZERO;
	@ApiModelProperty("推薦消費總額")
	private BigDecimal consumeMoney = BigDecimal.ZERO;
	@ApiModelProperty("可獲得獎金數")
	private BigDecimal toBeSettledMoney = BigDecimal.ZERO;
	@ApiModelProperty("累計獲得獎金數")
	private BigDecimal settledMoney = BigDecimal.ZERO;
	@ApiModelProperty("平台當前預期送出總點數")
	private BigDecimal totalPopularizeSettleMoney = BigDecimal.ZERO;
	@ApiModelProperty("活動說明")
	private String introduction;
	@ApiModelProperty("廣告位")
	private String banner;
}
