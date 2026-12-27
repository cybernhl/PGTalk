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
 * 信用卡消费记录明细实体类
 *
 * @author BladeX
 * @since 2021-09-06
 */
@Data
@TableName("im_credit_card_consumer_detail_record")
@ApiModel(value = "CreditCardConsumerDetailRecord对象", description = "信用卡消费记录明细")
public class CreditCardConsumerDetailRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用户ID
	 */
	@ApiModelProperty(value = "用户ID")
	private Long userId;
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
	 * 平台订单号
	 */
	@ApiModelProperty(value = "平台订单号")
	private String orderNo;
	/**
	 * 交易描述
	 */
	@ApiModelProperty(value = "交易描述")
	private String transactionDesc;
	/**
	 * 支付时间
	 */
	@ApiModelProperty(value = "支付时间")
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
	 * 交易类型 0 取消授权 1 授权 2 消费 3 退款
	 */
	@ApiModelProperty(value = "交易类型 0 取消授权 1 授权 2 消费 3 退款")
	private Integer tradeType;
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

}
