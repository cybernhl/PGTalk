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
package org.springblade.creditcard.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 信用卡消费记录实体类
 *
 * @author BladeX
 * @since 2021-03-22
 */
@Data
@TableName("im_credit_card_consumer_record")
@ApiModel(value = "CreditCardConsumerRecord对象", description = "信用卡消费记录")
public class CreditCardConsumerRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.ASSIGN_ID)
	private String id;
	/**
	 * 用户ID
	 */
	@ApiModelProperty(value = "用户ID")
	private Long userId;
	/**
	 * 对方ID
	 */
	@ApiModelProperty(value = "对方ID")
	private Long destId;
	/**
	 * 付款金额
	 */
	@ApiModelProperty(value = "付款金额")
	private BigDecimal amount;
	/**
	 * 银行卡号
	 */
	@ApiModelProperty(value = "银行卡号")
	private String cardNumber;
	/**
	 * 授权码
	 */
	@ApiModelProperty(value = "授权码")
	private String authCode;
	/**
	 * 银行流水号
	 */
	@ApiModelProperty(value = "银行流水号")
	private String transactionId;
	/**
	 * 交易描述
	 */
	@ApiModelProperty(value = "交易描述")
	private String transactionDesc;
	/**
	 * 订单类型 0 扫码支付 1 大车队 2 购买PGP 3 购买钻石
	 */
	@ApiModelProperty(value = "订单类型 0 扫码支付 1 大车队 2 购买PGP 3 购买钻石")
	private Integer orderType;
	/**
	 * 交易状态 0 待支付 1 支付成功 2 支付失败 3 支付取消
	 */
	@ApiModelProperty(value = "交易状态 0 待支付 1 支付成功 2 支付失败 3 支付取消")
	private Integer payStatus;
	/**
	 * 订单状态 0 正常 1 退款中 2 退款
	 */
	@ApiModelProperty(value = "订单状态 0 正常 1 退款中 2 退款")
	private Integer orderStatus;
	/**
	 * 清算状态 0 待核销 1 核销
	 */
	@ApiModelProperty(value = "清算状态 0 待核销 1 核销")
	private Integer clearStatus;
	/**
	 * 交易状态描述
	 */
	@ApiModelProperty(value = "交易状态描述")
	private String payStatusDesc;
	/**
	 * 回调信息
	 */
	@ApiModelProperty(value = "回调信息")
	private String callbackMessage;
	/**
	 * 交易时间
	 */
	@ApiModelProperty(value = "交易时间")
	private LocalDateTime payTime;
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

	/**
	 * 平台订单号
	 */
	@ApiModelProperty(value = "平台订单号")
	private String orderNo;

	/**
	 * 关联ID
	 */
	@ApiModelProperty(value = "关联ID")
	private String associateId;

	/**
	 * 信用卡类型
	 */
	@ApiModelProperty(value = "信用卡类型")
	private String creditCardType;

	/**
	 * 扩展数据
	 */
	@ApiModelProperty(value = "扩展数据")
	private String extendData;
}
