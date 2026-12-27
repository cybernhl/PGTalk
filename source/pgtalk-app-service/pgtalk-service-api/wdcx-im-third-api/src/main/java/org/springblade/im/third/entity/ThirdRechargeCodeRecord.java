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

import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;
import java.io.Serializable;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import org.springblade.common.json.BigDecimalToStringSerialize;

/**
 * 儲值碼儲值記錄实体类
 *
 * @author BladeX
 * @since 2022-10-20
 */
@Data
@TableName("im_third_recharge_code_record")
@ApiModel(value = "ThirdRechargeCodeRecord对象", description = "儲值碼儲值記錄")
public class ThirdRechargeCodeRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	private String id;
	/**
	 * 商户名
	 */
	@ApiModelProperty(value = "商户名")
	private String mchName;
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
	 * 应用id
	 */
	@ApiModelProperty(value = "应用id")
	private String mchId;
	/**
	 * 商户订单号
	 */
	@ApiModelProperty(value = "商户订单号")
	private String outTradeNo;
	/**
	 * 儲值金额
	 */
	@ApiModelProperty(value = "儲值金额")
	private BigDecimal amount;
	/**
	 * 交易状态
	 */
	@ApiModelProperty(value = "交易状态 PENDING 待確認 SUCCESS 成功 ERROR 失敗 CANCEL 取消")
	private String tradeState;
	/**
	 * 交易状态描述
	 */
	@ApiModelProperty(value = "交易状态描述")
	private String tradeStateDesc;
	/**
	 * 附加数据
	 */
	@ApiModelProperty(value = "附加数据")
	private String attach;
	/**
	 * 儲值碼
	 */
	@ApiModelProperty(value = "儲值碼")
	private String rechargeCode;
	/**
	 * 儲值時間
	 */
	@ApiModelProperty(value = "儲值時間")
	private LocalDateTime rechargeTime;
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

}
