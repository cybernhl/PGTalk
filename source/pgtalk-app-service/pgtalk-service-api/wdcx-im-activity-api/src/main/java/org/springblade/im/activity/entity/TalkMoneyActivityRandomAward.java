/*
 *      Copyright (c) 2018-2028, Chill Zhuang All rights reserved.
 *
 *  Redistribution and use in source and binary forms, with or without
 *  modification, are permitted provided that the following conditions are met:
 *
 *  Redistributions of source code must retain the above copyright notice,
 *  this list of conditions and the following disclaimer.
 *  Redistributions in binary form must reproduce the above copyright
 *  notice, this list of conditions and the following disclaimer in the
 *  documentation and/or other materials provided with the distribution.
 *  Neither the name of the dreamlu.net developer nor the names of its
 *  contributors may be used to endorse or promote products derived from
 *  this software without specific prior written permission.
 *  Author: Chill 庄骞 (smallchill@163.com)
 */
package org.springblade.im.activity.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * TalkMoney活动随机奖励实体类
 *
 * @author BladeX
 * @since 2021-05-07
 */
@Data
@TableName("im_talk_money_activity_random_award")
@ApiModel(value = "TalkMoneyActivityRandomAward对象", description = "TalkMoney活动随机奖励")
public class TalkMoneyActivityRandomAward implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 活动类型 0 好友通讯 1 Life关注 2 Life发文 3 站内交友 4 消费满额返利
	 */
	@ApiModelProperty(value = "活动类型 0 好友通讯 1 Life关注 2 Life发文 3 站内交友 4 消费满额返利")
	private Integer activityType;
	/**
	 * 数量
	 */
	@ApiModelProperty(value = "数量")
	private Integer amount;
	/**
	 * 剩余数量
	 */
	@ApiModelProperty(value = "剩余数量")
	private Integer remainAmount;
	/**
	 * 奖励数量
	 */
	@ApiModelProperty(value = "奖励数量")
	private BigDecimal awardAmount;


}
