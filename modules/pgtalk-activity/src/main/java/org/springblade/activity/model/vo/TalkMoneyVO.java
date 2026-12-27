package org.springblade.activity.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.im.activity.vo.TalkMoneyActivityMainVO;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * TalkMoney活动
 *
 * @author Tyd
 * @date 2021/05/08 15:50
 */
@Data
public class TalkMoneyVO implements Serializable {

	@ApiModelProperty("活动列表")
	private List<TalkMoneyActivityMainVO> activityList;

	@ApiModelProperty("每日营收")
	private BigDecimal dayMoney;

	@ApiModelProperty("每月营收")
	private BigDecimal monthMoney;

	@ApiModelProperty("总营收")
	private BigDecimal totalMoney;

	@ApiModelProperty("消费金额")
	private BigDecimal consumerMoney;

	@ApiModelProperty("广告位")
	private String advert;

	@ApiModelProperty("铁粉计划banner位")
	private String popularizeBanner;
}
