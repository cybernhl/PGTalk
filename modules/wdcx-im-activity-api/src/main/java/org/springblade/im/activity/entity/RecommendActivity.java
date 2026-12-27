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
 * 推荐活动实体类
 *
 * @author BladeX
 * @since 2020-10-21
 */
@Data
@TableName("im_recommend_activity")
@ApiModel(value = "RecommendActivity对象", description = "推荐活动")
public class RecommendActivity implements Serializable {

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
	private String title;
	/**
	 * 充值最低限制
	 */
	@ApiModelProperty(value = "充值最低限制")
	private BigDecimal rechargeLimit;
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
	 * 一代回馈
	 */
	@ApiModelProperty(value = "一代回馈")
	private BigDecimal oneGiveBack;
	/**
	 * 二代回馈
	 */
	@ApiModelProperty(value = "二代回馈")
	private BigDecimal twoGiveBack;
	/**
	 * 三代回馈
	 */
	@ApiModelProperty(value = "三代回馈")
	private BigDecimal thirdGiveBack;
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
	 * 状态 0 不启用 1 启用
	 */
	@ApiModelProperty(value = "状态 0 不启用 1 启用")
	private Integer status;
	/**
	 * 返利限制
	 */
	@ApiModelProperty(value = "返利限制")
	private BigDecimal giveBackLimit;

	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;
}
