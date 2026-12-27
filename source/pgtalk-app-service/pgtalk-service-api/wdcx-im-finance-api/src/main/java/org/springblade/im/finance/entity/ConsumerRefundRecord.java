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
 * 消费退款记录实体类
 *
 * @author BladeX
 * @since 2021-03-22
 */
@Data
@TableName("im_consumer_refund_record")
@ApiModel(value = "ConsumerRefundRecord对象", description = "消费退款记录")
public class ConsumerRefundRecord implements Serializable {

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
	 * 商家id
	 */
	@ApiModelProperty(value = "商家id")
	private Long businessId;
	/**
	 * 流水号
	 */
	@ApiModelProperty(value = "流水号")
	private String transactionId;
	/**
	 * 订单号
	 */
	@ApiModelProperty(value = "订单号")
	private Long orderNo;
	/**
	 * 退款金额
	 */
	@ApiModelProperty(value = "退款金额")
	private BigDecimal refundMoney;
	/**
	 * 订单金额
	 */
	@ApiModelProperty(value = "订单金额")
	private BigDecimal orderMoney;
	/**
	 * 商家退款金额
	 */
	@ApiModelProperty(value = "商家退款金额")
	private BigDecimal merchantRefundMoney;
	/**
	 * 订单类型 0 PGP 1 信用卡
	 */
	@ApiModelProperty(value = "订单类型 0 PGP 1 信用卡")
	private Integer payType;
	/**
	 * 退款状态 0 待处理 1 成功
	 */
	@ApiModelProperty(value = "退款状态 0 待处理 1 成功")
	private Integer refundStatus;
	/**
	 * 退款描述
	 */
	@ApiModelProperty(value = "退款描述")
	private String refundDesc;
	/**
	 * 扩展字段
	 */
	@ApiModelProperty(value = "扩展字段")
	private String extendData;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;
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
	 * 结算状态 0 未结算 1 已结算
	 */
	@ApiModelProperty(value = "结算状态 0 未结算 1 已结算")
	private Integer withdrawStatus;


}
