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
 * 購滿Pgp活动條件 实体类
 *
 * @author BladeX
 *
 */
@Data
@TableName("im_pgp_purchase_presentation_condition")
@ApiModel(value = "PgpPurchasePresentationCondition对象", description = "Pgp活动")
public class PgpPurchasePresentationCondition implements Serializable {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 活动Id
	 */
	@ApiModelProperty(value = "活动Id")
	private Long activityId;
	/**
	 * 最低購點额度（區間最低）
	 */
	@ApiModelProperty(value = "最低購點额度")
	private BigDecimal purchaseLimit;
	/**
	 * 最高消費額度（區間最高）
	 */
	@ApiModelProperty(value = " 最高消費額度")
	private BigDecimal purchaseMax;
	/**
	 * 贈送金額
	 */
	@ApiModelProperty(value = "贈送金額")
	private BigDecimal giftAmount;
	/**
	 * 最高贈送金額
	 */
	@ApiModelProperty(value = "最高贈送金額")
	private BigDecimal giftAmountMax;
	/**
	 * 贈送方式
	 */
	@ApiModelProperty(value = "贈送方式 0:PGP  1:PT 2钻石")
	private Integer giftType;
	/**
	 * 贈送類型
	 *
	 */
	@ApiModelProperty(value = "贈送類型  0：固定贈送  1：按購買比例贈送 ")
	private Integer presentationType;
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
	 * 分級
	 */
	@ApiModelProperty(value = "分級")
	private Integer gradeType;

}
