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

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * TalkMoney活动实体类
 *
 * @author BladeX
 * @since 2021-05-07
 */
@Data
@TableName("im_talk_money_activity")
@ApiModel(value = "TalkMoneyActivity对象", description = "TalkMoney活动")
public class TalkMoneyActivity implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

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
	 * 状态 0 未启用 1 启用
	 */
	@ApiModelProperty(value = "状态 0 未启用 1 启用")
	private Integer status;
	/**
	 * 扩展数据
	 */
	@ApiModelProperty(value = "扩展数据")
	private String extendData;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private String operator;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@TableField(fill = FieldFill.INSERT)
	private LocalDateTime createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private LocalDateTime updateTime;

}
