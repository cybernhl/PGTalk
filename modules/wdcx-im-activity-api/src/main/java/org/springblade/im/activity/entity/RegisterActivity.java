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
import java.util.Date;

/**
 * 注册活动实体类
 *
 * @author BladeX
 * @since 2020-09-18
 */
@Data
@TableName("im_register_activity")
@ApiModel(value = "RegisterActivity对象", description = "注册活动")
public class RegisterActivity implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 活动名
	 */
	@ApiModelProperty(value = "活动名")
	private String name;
	/**
	 * 开始时间
	 */
	@ApiModelProperty(value = "开始时间")
	private Date startTime;
	/**
	 * 结束时间
	 */
	@ApiModelProperty(value = "结束时间")
	private Date endTime;
	/**
	 * 赠送数量
	 */
	@ApiModelProperty(value = "赠送数量")
	private BigDecimal amount;
	/**
	 * 状态 0 关闭 1 启用
	 */
	@ApiModelProperty(value = "状态 0 关闭 1 启用")
	private Integer status;
	/**
	 * 是否有特定条件 0 否 1 是
	 */
	@ApiModelProperty(value = "是否有特定条件 0 否 1 是")
	private Integer specificConditions;
	/**
	 * 特定条件
	 */
	@ApiModelProperty(value = "特定条件")
	private String specificConditionsDesc;
	/**
	 * 活动类型
	 */
	@ApiModelProperty(value = "活动类型: 1: 赠送给注册用户 2. 赠送给邀请人")
	private Integer activityType;
	/**
	 * 创建时间
	 */
	@TableField(fill = FieldFill.INSERT)
	@ApiModelProperty(value = "创建时间")
	private Date createTime;
	/**
	 * 修改时间
	 */
	@TableField(fill = FieldFill.INSERT_UPDATE)
	@ApiModelProperty(value = "修改时间")
	private Date updateTime;
	/**
	 * 本次活动最大返现金额
	 */
	@ApiModelProperty(value = "本次活动最大返现金额")
	private BigDecimal maxAmount;
	/**
	 * 被邀请人最小充值
	 */
	@ApiModelProperty(value = "被邀请人最小充值")
	private BigDecimal minUserRecharge;
	/**
	 * 邀请人最小充值
	 */
	@ApiModelProperty(value = "邀请人最小充值")
	private BigDecimal minRecommendRecharge;

	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;

	/**
	 * 贈送方式
	 */
	@ApiModelProperty(value = "贈送方式 0:PGP  1:PT")
	private Integer giftType;
}
