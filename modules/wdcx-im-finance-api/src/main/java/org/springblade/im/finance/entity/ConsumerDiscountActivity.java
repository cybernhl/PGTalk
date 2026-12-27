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
package org.springblade.im.finance.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 消费优惠活动实体类
 *
 * @author BladeX
 * @since 2020-12-09
 */
@Data
@TableName("im_consumer_discount_activity")
@ApiModel(value = "ConsumerDiscountActivity对象", description = "消费优惠活动")
public class ConsumerDiscountActivity implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 活动名称
	 */
	@ApiModelProperty(value = "活动名称")
	private String activityName;
	/**
	 * 活动介绍
	 */
	@ApiModelProperty(value = "活动介绍")
	private String activityDesc;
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
	 * 直接推荐优惠类型 0 满减优惠 1 折扣优惠
	 */
	@ApiModelProperty(value = "直接推荐优惠类型 0 满减优惠 1 折扣优惠")
	private Integer recommendDiscountType;
	/**
	 * 非直接推荐优惠类型 0 满减优惠 1 折扣优惠
	 */
	@ApiModelProperty(value = "非直接推荐优惠类型 0 满减优惠 1 折扣优惠")
	private Integer noRecommendDiscountType;
	/**
	 * 直接推荐优惠条件 0 第一次消费 1 注册当天消费 2 不限
	 */
	@ApiModelProperty(value = "直接推荐优惠条件 0 第一次消费 1 注册当天消费 2 不限")
	private Integer recommendDiscountCondition;
	/**
	 * 非直接推荐优惠条件 0 第一次消费 1 注册当天消费 2 不限
	 */
	@ApiModelProperty(value = "非直接推荐优惠条件 0 第一次消费 1 注册当天消费 2 不限")
	private Integer noRecommendDiscountCondition;
	/**
	 * 直接推荐公司承担限制
	 */
	@ApiModelProperty(value = "直接推荐公司承担限制")
	private Integer recommendDiscountBearLimit;
	/**
	 * 非直接推荐公司承担限制
	 */
	@ApiModelProperty(value = "非直接推荐公司承担限制")
	private Integer noRecommendDiscountBearLimit;
	/**
	 * 参与店家
	 */
	@ApiModelProperty(value = "参与店家")
	private String participant;
	/**
	 * 状态 1：启用 0：未启用
	 */
	@ApiModelProperty(value = "状态 1：启用 0：未启用")
	private Integer status;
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

	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;


}
