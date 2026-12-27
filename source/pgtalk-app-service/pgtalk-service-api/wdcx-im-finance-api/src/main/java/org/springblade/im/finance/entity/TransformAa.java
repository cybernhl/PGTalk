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
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * AA收款实体类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_transform_aa")
@ApiModel(value = "TransformAa对象", description = "AA收款")
public class TransformAa implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	@TableField("userId")
	private Long userId;
	@TableField("destId")
	private Long destId;
	/**
	* 起始发送对象 0 个人 1 群组
	*/
		@ApiModelProperty(value = "起始发送对象 0 个人 1 群组")
		@TableField("destType")
	private Integer destType;
	/**
	* 总金额
	*/
		@ApiModelProperty(value = "总金额")
		@TableField("totalAmount")
	private BigDecimal totalAmount;
	/**
	* 付款人数
	*/
		@ApiModelProperty(value = "付款人数")
		private Integer counts;
	@TableField("createTime")
	private Long createTime;
	@TableField("updateTime")
	private Long updateTime;
	/**
	* 0-进行中 1-已经结束
	*/
		@ApiModelProperty(value = "0-进行中 1-已经结束")
		private Integer status;
	private String msg;


}
