package org.springblade.im.activity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * TalkMoney活动初始化数据
 *
 * @author Tyd
 * @date 2021-06-02 10:47
 */
@Data
public class TalkMoneyActivityMainVO implements Serializable {

	@ApiModelProperty("标题")
	private String title;

	@ApiModelProperty("副标题")
	private String subTitle;

	@ApiModelProperty("奖励说明")
	private String rewardDesc;

	@ApiModelProperty("图标")
	private String iconUrl;

	/**
	 * 活动类型 0 好友通讯 1 Life关注 2 Life发文 3 站内交友 4 消费满额返利
	 */
	@ApiModelProperty(value = "活动类型 0 好友通讯 1 Life关注 2 Life发文 3 站内交友 4 消费满额返利")
	private Integer activityType;
	/**
	 * 活动条件
	 */
	@ApiModelProperty(value = "活动条件")
	private Integer activityCondition;
	/**
	 * 活动上限
	 */
	@ApiModelProperty(value = "活动上限")
	private Integer activityLimit;
	/**
	 * 活动奖励
	 */
	@ApiModelProperty(value = "活动奖励")
	private BigDecimal activityAward;
	/**
	 * 扩展数据
	 */
	@ApiModelProperty(value = "扩展数据")
	private String extendData;
	/**
	 * 完成数量
	 */
	@ApiModelProperty(value = "完成数量")
	private BigDecimal completeNum;
}
