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

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import java.io.Serializable;

import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 商家代理商结算报表明细实体类
 *
 * @author BladeX
 * @since 2021-08-26
 */
@Data
@TableName("im_business_agent_withdraw_detail")
@ApiModel(value = "BusinessAgentWithdrawDetail对象", description = "商家代理商结算报表明细")
public class BusinessAgentWithdrawDetail implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 商家用户id
	 */
	@ApiModelProperty(value = "商家用户id")
	private Long userId;
	/**
	 * 总收益
	 */
	@ApiModelProperty(value = "总收益")
	private BigDecimal amount;
	/**
	 * 退款金额
	 */
	@ApiModelProperty(value = "退款金额")
	private BigDecimal refund;
	/**
	 * 实际结算金额
	 */
	@ApiModelProperty(value = "实际结算金额")
	private BigDecimal realMoney;
	/**
	 * 提现id
	 */
	@ApiModelProperty(value = "提现id")
	private Long withdrawId;
	/**
	 * 结算范围
	 */
	@ApiModelProperty(value = "结算范围")
	private String withdrawScope;


}
