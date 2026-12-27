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
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 购买钻石记录实体类
 *
 * @author BladeX
 * @since 2021-06-22
 */
@Data
@TableName(value = "im_diamond_purchase_record", autoResultMap =true)
@ApiModel(value = "DiamondPurchaseRecord对象", description = "购买钻石记录")
public class DiamondPurchaseRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * id
	 */
	@ApiModelProperty(value = "id")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 錢包記錄流水號
	 */
	@ApiModelProperty(value = "錢包記錄流水號")
	private Long flowId;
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
	 * 付款方式 1  PGTalk購買 2 蘋果內購
	 */
	@ApiModelProperty(value = "付款方式 1  PGTalk購買 2 蘋果內購 3 LinePay")
	private Integer payModel;
	/**
	 * 货币类型 0 PGP 1 钻石
	 */
	@ApiModelProperty(value = "支付PGP")
	private BigDecimal payPgp;

	/**
	 * 支付PT
	 */
	@ApiModelProperty(value = "支付PT")
	private BigDecimal payPt;

	/**
	 * 支付NT$
	 */
	@ApiModelProperty(value = "支付NT$")
	private BigDecimal payMoney;

	/**
	 * 交易订单号
	 */
	@ApiModelProperty(value = "交易订单号")
	private String transactionId;

	@ApiModelProperty(value = "内购订单号")
	private String purchaseOrderNumber;

	/**
	 * 应用类型 1 安卓 2 ios
	 */
	@ApiModelProperty(value = "应用类型 1 安卓 2 ios")
	private Integer appType;
	/**
	 * 状态 0 提交订单 1 成功 2 失败
	 */
	@ApiModelProperty(value = "状态 0 待付款 1 成功 2 失败 3 已取消")
	private Integer status;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;
	/**
	 * 購買時間
	 */
	@ApiModelProperty(value = "購買時間")
	private LocalDateTime createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	@TableField(fill = FieldFill.UPDATE)
	private LocalDateTime updateTime;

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
	 * 0 购买 1 消耗
	 */
	@ApiModelProperty(value = "0 购买 1 消耗")
	private Integer destType;

	/**
	 * 变化描述
	 */
	@ApiModelProperty(value = "变化描述", example = "儲值，直播打賞，視訊聊天，文字聊天")
	private String description;

	/**
	 * 活動ID
	 */
	@ApiModelProperty(value = "活動ID")
	private Long activityId;

	/**
	 * 票据
	 */
	@ApiModelProperty(value = "票据")
	private String bill;

	@ApiModelProperty(value = "汇款类型")
	private String remittanceType;

	/**
	 * 收款信息
	 */
	@ApiModelProperty(value = "收款信息", example = "{ \"account\": \"1111111111\", \"bankBranch\": \"支行\", \"bankName\": \"中国银行\", \"payee\": \"SS\" }")
	@TableField(value = "receive_account", typeHandler = FastjsonTypeHandler.class)
	private ExtendData receiveAccount;

	@ApiModelProperty(value = "操作人")
	@TableField(fill = FieldFill.UPDATE)
	private String operator;
}
