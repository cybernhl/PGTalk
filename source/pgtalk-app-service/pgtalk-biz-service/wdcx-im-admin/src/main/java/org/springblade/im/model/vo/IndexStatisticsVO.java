package org.springblade.im.model.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.json.BigDecimalToStringSerialize;
import org.springblade.im.user.vo.UserStatisticsVO;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 首页统计VO
 *
 * @author Tyd
 * @date 2020/07/10 10:44
 */
@Data
@ApiModel(value = "IndexStatisticsVO对象", description = "首页统计")
public class IndexStatisticsVO implements Serializable {

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("總PGP點數")
	private BigDecimal pgpTotal;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("已提现點數")
	private BigDecimal withdrawSuccessTotal;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("提现审核中點數")
	private BigDecimal withdrawVerifyTotal;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("汇款充值點數")
	private BigDecimal remitMoneyTotal;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("汇款赠送點數")
	private BigDecimal remitMoneyGiveTotal;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("金砖充值点数")
	private BigDecimal jzRechargeTotal;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("抽奖赠送点数")
	private BigDecimal lotteryTotal;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("后台加点数")
	private BigDecimal systemAddMoneyTotal;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("后台扣点数")
	private BigDecimal systemSubMoneyTotal;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("购买抽奖点数")
	private BigDecimal buyActivityCountTotal;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("当前红包未领取点数")
	private BigDecimal redPacketNoDrawTotal;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("当前转账未领取点数")
	private BigDecimal transferNoDrawTotal;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("持仓返利")
	private BigDecimal positionRebateTotal;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("注册赠送")
	private BigDecimal registrationGiftTotal;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("推荐回馈")
	private BigDecimal recommendFeedbackTotal;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("奖品兑换")
	private BigDecimal prizeRedemptionTotal;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty("兑换退还")
	private BigDecimal prizeRedemptionReturnTotal;

	@ApiModelProperty("注册用户数量")
	private Integer registerUserTotal;

	@ApiModelProperty("今日注册用户数量")
	private Integer todayRegisterUserTotal;

	@ApiModelProperty("商家数量")
	private Integer businessTotal;

	@ApiModelProperty("当前在线用户数量")
	private Integer onlineUserTotal;

	@ApiModelProperty("近7日活跃用户")
	private List<UserStatisticsVO> loginCount;

	@ApiModelProperty("近7日新增用户")
	private List<UserStatisticsVO> registerCount;

	@ApiModelProperty("近7日新增商户")
	private List<UserStatisticsVO> businessCount;

	@ApiModelProperty("实时在线用户数统计")
	private List<UserStatisticsVO> realTimeOnlineCount;
}
