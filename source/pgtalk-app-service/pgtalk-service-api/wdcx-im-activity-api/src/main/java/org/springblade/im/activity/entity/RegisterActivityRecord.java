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
package org.springblade.im.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 注册活动记录实体类
 *
 * @author BladeX
 * @since 2020-09-18
 */
@Data
@TableName("im_register_activity_record")
@ApiModel(value = "RegisterActivityRecord对象", description = "注册活动记录")
public class RegisterActivityRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 活动id
	 */
	@ApiModelProperty(value = "活动id")
	private Long activityId;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;
	/**
	 * 推荐人id
	 */
	@ApiModelProperty(value = "推荐人id")
	private Long recommendId;
	/**
	 * 赠送数量
	 */
	@ApiModelProperty(value = "赠送数量")
	private BigDecimal amount;
	/**
	 * 关联id
	 */
	@ApiModelProperty(value = "关联id")
	private String associateId;
	/**
	 * 活动类型: 1: 赠送给注册用户 2. 赠送给邀请人
	 */
	@ApiModelProperty(value = "活动类型: 1: 赠送给注册用户 2. 赠送给邀请人")
	private Integer activityType;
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

	/**
	 * 贈送方式
	 */
	@ApiModelProperty(value = "贈送方式 0:PGP  1:PT")
	private Integer giftType;
}
