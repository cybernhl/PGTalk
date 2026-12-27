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

import java.io.Serializable;
import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 实体类
 *
 * @author Tyd
 * @since 2020-03-18
 */
@Data
@TableName("im_wallet")
@ApiModel(value = "Wallet对象", description = "Wallet对象")
public class Wallet implements Serializable {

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

	private BigDecimal money;

	private BigDecimal maxdraw;

	/**
	 * 冻结金额
	 */
	@ApiModelProperty(value = "冻结金额")
	private BigDecimal frozen;

	/**
	 * 状态
	 */
	@ApiModelProperty(value = "状态")
	private Integer status;

	/**
	 * 直播打赏金额
	 */
	@ApiModelProperty(value = "直播打赏金额")
	private BigDecimal liveMoney;

	/**
	 * 商家收入金额
	 */
	@ApiModelProperty(value = "商家收入金额")
	private BigDecimal merchantMoney;

	/**
	 * 钻石
	 */
	@ApiModelProperty(value = "钻石")
	private BigDecimal diamond;

	/**
	 * 直播收入钻石
	 */
	@ApiModelProperty(value = "直播收入钻石")
	private BigDecimal liveDiamond;

	/**
	 * 声聊收入钻石
	 */
	@ApiModelProperty(value = "声聊收入钻石")
	private BigDecimal voiceDiamond;

	/**
	 * 用户PT
	 */
	@ApiModelProperty(value = "用户PT")
	private BigDecimal ptMoney;
}
