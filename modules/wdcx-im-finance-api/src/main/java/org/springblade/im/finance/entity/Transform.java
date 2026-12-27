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

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 转账记录实体类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Data
@TableName("im_transform")
@ApiModel(value = "Transform对象", description = "转账记录")
public class Transform implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	@TableField("userId")
	private Long userId;
	@TableField("destId")
	private Long destId;
	private BigDecimal amount;
	private String msg;
	/**
	 * 1待收钱2确认收钱3退回
	 */
	@ApiModelProperty(value = "1待收钱2确认收钱3退回")
	private Integer status;
	@TableField("sendTime")
	private Long sendTime;
	@TableField("confirmTime")
	private Long confirmTime;
	@TableField("groupId")
	private Long groupId;


}
