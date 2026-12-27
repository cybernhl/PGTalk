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
 * 推荐活动統計实体类
 *
 * @author BladeX
 * @since 2020-10-21
 */
@Data
@TableName("im_recommend_activity_statistics")
@ApiModel(value = "RecommendActivityStatistics对象", description = "推荐活动統計")
public class RecommendActivityStatistics implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;
	/**
	 * 一代回馈
	 */
	@ApiModelProperty(value = "一代回馈")
	private BigDecimal oneGiveBackAmount;
	/**
	 * 一代推薦數量
	 */
	@ApiModelProperty(value = "一代推薦數量")
	private Integer oneRecommendNum;
	/**
	 * 二代回馈
	 */
	@ApiModelProperty(value = "二代回馈")
	private BigDecimal twoGiveBackAmount;
	/**
	 * 二代推薦數量
	 */
	@ApiModelProperty(value = "二代推薦數量")
	private Integer twoRecommendNum;
	/**
	 * 三代回馈
	 */
	@ApiModelProperty(value = "三代回馈")
	private BigDecimal thirdGiveBackAmount;
	/**
	 * 三代推薦數量
	 */
	@ApiModelProperty(value = "三代推薦數量")
	private Integer thirdRecommendNum;
	/**
	 * 奖金总计
	 */
	@ApiModelProperty(value = "奖金总计")
	private BigDecimal giveBackTotal;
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
