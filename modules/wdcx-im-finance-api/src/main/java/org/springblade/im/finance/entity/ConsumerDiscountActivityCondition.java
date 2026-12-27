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
import java.math.BigDecimal;
import java.util.Date;

/**
 * 消费优惠活动条件实体类
 *
 * @author BladeX
 * @since 2020-12-09
 */
@Data
@TableName("im_consumer_discount_activity_condition")
@ApiModel(value = "ConsumerDiscountActivityCondition对象", description = "消费优惠活动条件")
public class ConsumerDiscountActivityCondition implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 活动ID
	 */
	@ApiModelProperty(value = "活动ID")
	private Long activityId;
	/**
	 * 优惠类型 0 满减优惠 1 折扣优惠
	 */
	@ApiModelProperty(value = "优惠类型 0 满减优惠 1 折扣优惠")
	private Integer discountType;
	/**
	 * 目标 0 直接推荐 1 非直接推荐
	 */
	@ApiModelProperty(value = "目标 0 直接推荐 1 非直接推荐")
	private Integer targetType;
	/**
	 * 消费额度
	 */
	@ApiModelProperty(value = "消费额度")
	private BigDecimal complaintLimit;
	/**
	 * 优惠
	 */
	@ApiModelProperty(value = "优惠")
	private BigDecimal discount;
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


}
