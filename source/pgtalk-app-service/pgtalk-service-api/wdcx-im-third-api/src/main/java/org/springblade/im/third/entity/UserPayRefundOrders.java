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
package org.springblade.im.third.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户退款订单表实体类
 *
 * @author BladeX
 * @since 2020-09-01
 */
@Data
@TableName("im_user_pay_refund_orders")
@ApiModel(value = "UserPayRefundOrders对象", description = "用户退款订单表")
public class UserPayRefundOrders implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	private String id;
	/**
	 * 应用id
	 */
	@ApiModelProperty(value = "应用id")
	private String mchId;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;
	/**
	 * 商家id
	 */
	@ApiModelProperty(value = "商家id")
	private Long businessId;
	/**
	 * 商户订单号
	 */
	@ApiModelProperty(value = "商户订单号")
	private String outTradeNo;
	/**
	 * 平台支付订单号
	 */
	@ApiModelProperty(value = "平台支付订单号")
	private String transactionId;
	/**
	 * 商户退款订单号
	 */
	@ApiModelProperty(value = "商户退款订单号")
	private String outRefundNo;
	/**
	 * 退款id
	 */
	@ApiModelProperty(value = "平台退款订单号")
	private String refundId;
	/**
	 * 用戶退款金額
	 */
	@ApiModelProperty(value = "用戶退款金額")
	private BigDecimal refundFee;
	/**
	 * 用戶退款PT金額
	 */
	@ApiModelProperty(value = "用戶退款PT金額")
	private BigDecimal refundPtFee;
	/**
	 * 訂單总金额
	 */
	@ApiModelProperty(value = "訂單总金额")
	private BigDecimal totalFee;
	/**
	 * 商家退款金額
	 */
	@ApiModelProperty(value = "商家退款金額")
	private BigDecimal merchantRefundFee;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private Date createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	private Date updateTime;
	/**
	 * 回调地址
	 */
	@ApiModelProperty(value = "回调地址")
	private String notifyUrl;
	/**
	 * 交易状态
	 */
	@ApiModelProperty(value = "交易状态")
	private String refundState;
	/**
	 * 交易状态描述
	 */
	@ApiModelProperty(value = "交易状态描述")
	private String refundDesc;
	/**
	 * 回调状态 0 未回调 1 回调成功 2 回调失败
	 */
	@ApiModelProperty(value = "回调状态 0 未回调 1 回调成功 2 回调失败")
	private Integer callback;
	/**
	 * 回调时间
	 */
	@ApiModelProperty(value = "回调时间")
	private Date callbackTime;


}
