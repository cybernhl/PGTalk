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

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 活动奖品实体类
 *
 * @author BladeX
 * @since 2020-04-27
 */
@Data
@TableName("im_activity_prize")
@ApiModel(value = "ActivityPrize对象", description = "活动奖品")
public class ActivityPrize implements Serializable {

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
	 * 奖品
	 */
	@NotNull(message = "奖品不能为空")
	@ApiModelProperty(value = "奖品")
	private Integer prize;
	/**
	 * 奖品类型
	 */
	@NotNull(message = "奖品类型不能为空")
	@ApiModelProperty(value = "奖品类型")
	private Integer type;
	/**
	 * 最小限额
	 */
	@ApiModelProperty(value = "最小限额")
	private Double minNum;
	/**
	 * 最大限额
	 */
	@ApiModelProperty(value = "最大限额")
	private Double maxNum;
	/**
	 * 数量
	 */
	@NotNull(message = "数量不能为空")
	@ApiModelProperty(value = "数量")
	private Integer amount;
	/**
	 * 剩余数量
	 */
	@ApiModelProperty(value = "剩余数量")
	private Integer remainNum;
	/**
	 * 概率
	 */
	@NotNull(message = "概率不能为空")
	@ApiModelProperty(value = "概率")
	private BigDecimal probability;


}
