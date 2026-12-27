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
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 墨攻记录实体类
 *
 * @author BladeX
 * @since 2020-12-24
 */
@Data
@TableName("im_mohist_record")
@ApiModel(value = "MohistRecord对象", description = "墨攻记录")
public class MohistRecord implements Serializable {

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
	 * 交易id
	 */
	@ApiModelProperty(value = "交易id")
	private String transactionId;
	/**
	 * 交易类型
	 */
	@ApiModelProperty(value = "交易类型 0 汇款 1 提现 2 兑换")
	private Integer tradeType;
	/**
	 * 方法
	 */
	@ApiModelProperty(value = "方法")
	private String method;
	/**
	 * 金额
	 */
	@ApiModelProperty(value = "金额")
	private BigDecimal amount;
	/**
	 * 状态 1 成功 2 失败
	 */
	@ApiModelProperty(value = "状态 1 成功 2 失败")
	private Integer status;
	/**
	 * 状态描述
	 */
	@ApiModelProperty(value = "状态描述")
	private String statusDesc;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@TableField(fill = FieldFill.INSERT)
	private Date createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private Date updateTime;


}
