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
import java.time.LocalDateTime;

/**
 * 鑽石產品实体类
 *
 * @author BladeX
 * @since 2021-06-22
 */
@Data
@TableName("im_diamond_purchase_product")
@ApiModel(value = "DiamondPurchaseProduct对象", description = "鑽石產品")
public class DiamondPurchaseProduct implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 對應系統 1 安卓 2 ios
	 */
	@ApiModelProperty(value = "對應系統 1 安卓 2 ios")
	private Integer appType;
	/**
	 * 付款方式 1  PGTalk購買 2 蘋果內購
	 */
	@ApiModelProperty(value = "付款方式 1  PGTalk購買 2 蘋果內購")
	private Integer payModel;
	/**
	 * 鑽石數量
	 */
	@ApiModelProperty(value = "鑽石數量")
	private Integer buyCount;
	/**
	 * 贈送數量
	 */
	@ApiModelProperty(value = "贈送數量")
	private Integer sendCount;
	/**
	 * 所需NT$
	 */
	@ApiModelProperty(value = "所需NT$")
	private BigDecimal payMoney;
	/**
	 * 所需PGP
	 */
	@ApiModelProperty(value = "所需PGP")
	private BigDecimal payPgp;
	/**
	 * 所需PT
	 */
	@ApiModelProperty(value = "所需PT")
	private BigDecimal payPt;
	/**
	 * 內購產品ID
	 */
	@ApiModelProperty(value = "內購產品ID")
	private String productId;
	/**
	 * 狀態 1 啟用 2 停用
	 */
	@ApiModelProperty(value = "狀態 1 啟用 2 停用  ")
	private Integer status;
	/**
	 * 創建時間
	 */
	@ApiModelProperty(value = "創建時間")
	@TableField(fill = FieldFill.INSERT)
	private LocalDateTime createTime;
	/**
	 * 修改時間
	 */
	@ApiModelProperty(value = "修改時間")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private LocalDateTime updateTime;
	/**
	 * 修改人
	 */
	@ApiModelProperty(value = "修改人")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private String operator;

	/**
	 * 活動ID
	 */
	@ApiModelProperty(value = "活動ID")
	private Long activityId;


}
