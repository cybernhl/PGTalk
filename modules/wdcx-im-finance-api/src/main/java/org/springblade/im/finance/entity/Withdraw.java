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
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.json.BigDecimalToStringSerialize;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 提现记录实体类
 *
 * @author Tyd
 * @since 2020-03-19
 */
@Data
@TableName(value = "im_withdraw", autoResultMap = true)
@ApiModel(value = "Withdraw对象", description = "提现记录")
public class Withdraw implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;
	/**
	 * 关联id
	 */
	@ApiModelProperty(value = "关联id")
	private String destId;
	/**
	 * 扩展数据
	 */
	@ApiModelProperty(value = "扩展数据", example = "{ \"account\": \"1111111111\", \"bankBranch\": \"横岗支行\", \"bankName\": \"中国银行\", \"payee\": \"达达\" }")
	@TableField(value = "extend_data", typeHandler = FastjsonTypeHandler.class)
	private ExtendData extendData;
	/**
	 * 提现金额
	 */
	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "提现金额")
	private BigDecimal amount;
	/**
	 * 到账金额
	 */
	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "到账金额")
	private BigDecimal money;
	/**
	 * 手续费
	 */
	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "手续费")
	private BigDecimal handlingFee;
	/**
	 * 状态
	 */
	@ApiModelProperty(value = "状态")
	private Integer status;
	/**
	 * 結賬方式
	 */
	@ApiModelProperty(value = "結賬方式")
	private Integer payType;
	/**
	 * 結賬类型
	 */
	@ApiModelProperty(value = "結賬类型")
	private Integer withdrawType;
	/**
	 * 完成时间
	 */
	@ApiModelProperty(value = "完成时间")
	private Long completeTime;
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
	 * 实际提现金额
	 */
	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "实际提现金额")
	private BigDecimal realAmount;
	/**
	 * 退还金额
	 */
	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "退还金额")
	private BigDecimal refundAmount;

	/**
	 * 退还钱包id
	 */
	@ApiModelProperty(value = "退还钱包id")
	private String refundWalletId;

	/**
	 * 退还备注
	 */
	@ApiModelProperty(value = "退还备注")
	private String refundRemark;

	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;

	/**
	 * 是否開具手續費發票 0 否 1 是
	 */
	@ApiModelProperty(value = "是否開具手續費發票 0 否 1 是")
	private Integer isCreateHandlingFeeInvoice;
}
