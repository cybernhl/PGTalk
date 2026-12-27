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
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.json.BigDecimalToStringSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 充值记录表实体类
 *
 * @author BladeX
 * @since 2020-03-19
 */
@Data
@TableName("im_recharge_record")
@ApiModel(value = "RechargeRecord对象", description = "充值记录表")
public class RechargeRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * id
	 */
	@ApiModelProperty(value = "id")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;
	/**
	 * 充值金额
	 */
	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "充值金额")
	private BigDecimal amount;
	/**
	 * 实际金额
	 */
	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "实际金额")
	private BigDecimal money;
	/**
	 * 汇率
	 */
	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "汇率")
	private BigDecimal exchangeRate;
	/**
	 * 来源 jz, fbs, bank
	 */
	@ApiModelProperty(value = "来源 jz, fbs, bank")
	private String source;
	/**
	 * 货币
	 */
	@ApiModelProperty(value = "货币")
	private String currency;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;
	/**
	 * 来源id
	 */
	@ApiModelProperty(value = "来源id")
	private String sourceId;
	/**
	 * 交易订单号
	 */
	@ApiModelProperty(value = "交易订单号")
	private String transactionId;
	/**
	 * 关联id
	 */
	@ApiModelProperty(value = "关联id")
	private Long destId;
	/**
	 * 状态
	 */
	@ApiModelProperty(value = "状态")
	private Integer status;
	/**
	 * 初始金额
	 */
	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "初始金额")
	private BigDecimal initBalance;
	/**
	 * 当前余额
	 */
	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "当前余额")
	private BigDecimal currentBalance;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private Long createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	private Long updateTime;
	/**
	 * 手续费
	 */
	private BigDecimal handlingFee;

}
