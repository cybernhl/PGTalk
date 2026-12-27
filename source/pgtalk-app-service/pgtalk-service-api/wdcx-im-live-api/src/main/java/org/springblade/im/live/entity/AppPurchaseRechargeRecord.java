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
package org.springblade.im.live.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 应用内购充值记录实体类
 *
 * @author BladeX
 * @since 2021-05-31
 */
@Data
@TableName("im_app_purchase_recharge_record")
@ApiModel(value = "AppPurchaseRechargeRecord对象", description = "应用内购充值记录")
public class AppPurchaseRechargeRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * id
	 */
	@ApiModelProperty(value = "id")
	private String id;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;
	/**
	 * 商品id
	 */
	@ApiModelProperty(value = "商品id")
	private String productId;
	/**
	 * 充值金额
	 */
	@ApiModelProperty(value = "充值金额")
	private BigDecimal rechargeAmount;
	/**
	 * 到账金额
	 */
	@ApiModelProperty(value = "到账金额")
	private BigDecimal receivedAmount;
	/**
	 * 交易订单号
	 */
	@ApiModelProperty(value = "交易订单号")
	private String transactionId;
	/**
	 * 状态
	 */
	@ApiModelProperty(value = "状态")
	private Integer status;
	/**
	 * 应用类型 1 安卓 2 ios
	 */
	@ApiModelProperty(value = "应用类型 1 安卓 2 ios")
	private Integer appType;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private LocalDateTime createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	private LocalDateTime updateTime;


}
