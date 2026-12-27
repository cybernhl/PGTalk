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
 * 推荐活动記錄实体类
 *
 * @author BladeX
 * @since 2020-10-21
 */
@Data
@TableName("im_recommend_activity_record")
@ApiModel(value = "RecommendActivityRecord对象", description = "推荐活动記錄")
public class RecommendActivityRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 活动id
	 */
	@ApiModelProperty(value = "活动id")
	private Long activityId;
	/**
	 * 活动名
	 */
	@ApiModelProperty(value = "活动名")
	private String title;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;
	/**
	 * 推荐用户id
	 */
	@ApiModelProperty(value = "推荐用户id")
	private Long recommendUserId;
	/**
	 * 等级
	 */
	@ApiModelProperty(value = "等级")
	private Integer level;
	/**
	 * 充值金额
	 */
	@ApiModelProperty(value = "充值金额")
	private BigDecimal rechargeAmount;
	/**
	 * 回馈金额
	 */
	@ApiModelProperty(value = "回馈金额")
	private BigDecimal giveBackAmount;
	/**
	 * 关联id
	 */
	@ApiModelProperty(value = "关联id")
	private String associateId;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@TableField(fill = FieldFill.INSERT)
	private Date createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private Date updateTime;

	@ApiModelProperty(value = "返利限制")
	private BigDecimal giveBackLimit;
}
