package org.springblade.activity.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.im.activity.entity.ActivityRecord;
import org.springblade.im.activity.entity.UserActivityPrize;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 扩展数据
 *
 * @author Tyd
 * @date 2020/3/18 10:30
 */
@Data
public class ActivityMainVO implements Serializable {

	@ApiModelProperty("活动id")
	private Long activityID;

	@ApiModelProperty("剩余时间")
	private String timeLeft;

	@ApiModelProperty("参与人数")
	private Long number;

	@ApiModelProperty("抽奖次数")
	private Long lottery;

	@ApiModelProperty("抽奖限制")
	private BigDecimal limit;

	@ApiModelProperty("是否满足条件")
	private Boolean suffice;

	@ApiModelProperty("是否启用购买抽奖次数")
	private Integer enableBuy;

	@ApiModelProperty("购买价格")
	private String price;

	@ApiModelProperty("我的奖品列表")
	private List<UserActivityPrize> prizeList;

	@ApiModelProperty("抽奖记录列表")
	private List<ActivityRecord> activityRecordList;

	@ApiModelProperty("中奖通知")
	private List<String> winningNotice;
}
