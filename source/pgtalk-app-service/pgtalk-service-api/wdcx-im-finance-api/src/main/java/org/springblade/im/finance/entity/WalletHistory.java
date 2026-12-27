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
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 实体类
 *
 * @author Tyd
 * @since 2020-03-16
 */
@Data
@TableName("im_wallet_history")
@ApiModel(value = "WalletHistory对象", description = "WalletHistory对象")
public class WalletHistory {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	@TableField("userId")
	private Long userId;
	/**
	 * 1充值2提现3发红包4收红包5发转账6收转账7红包退回8转账退回 9 帐号购买 10 AA收款 11 AA 付款
	 */
	@ApiModelProperty(value = "1充值2提现3发红包4收红包5发转账6收转账7红包退回8转账退回 9 帐号购买 10 AA收款 11 AA 付款")
	@TableField("moneyType")
	private Integer moneyType;

	private BigDecimal amount;
	/**
	 * 1个人id2群id3其它
	 */
	@ApiModelProperty(value = "1个人id2群id3其它")
	@TableField("destType")
	private Integer destType;

	@ApiModelProperty("交易对象id")
	@TableField("destId")
	private Long destId;

	@TableField("moneyDirect")
	private Integer moneyDirect;

	private String content;

	@TableField("occurTime")
	private Long occurTime;
	/**
	 * 1后台充值
	 */
	@ApiModelProperty(value = "1后台充值")
	@TableField("formType")
	private Integer formType;

	private Integer isdelete;

	private String extendData;

	/**
	 * 资金类型 0 普通 1 直播 2 商家
	 */
	private Integer walletType;

	@ApiModelProperty(value = "备注")
	private String remark;
}
