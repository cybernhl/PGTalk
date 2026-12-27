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
package org.springblade.im.user.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;

import java.io.Serializable;

import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 用户定时消息提醒实体类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Data
@TableName("im_user_alert")
@ApiModel(value = "UserAlert对象", description = "用户定时消息提醒")
public class UserAlert implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 添加定时任务的用户
	 */
	@ApiModelProperty(value = "添加定时任务的用户")
	@TableField("userId")
	private Long userId;
	/**
	 * 提醒内容 原样返回
	 */
	@ApiModelProperty(value = "提醒内容 原样返回")
	private String content;
	/**
	 * 定时任务创建时间
	 */
	@ApiModelProperty(value = "定时任务创建时间")
	private Long createtime;
	/**
	 * 定时任务完成时间
	 */
	@ApiModelProperty(value = "定时任务完成时间")
	private Long exptime;
	/**
	 * 定时任务时间
	 */
	@ApiModelProperty(value = "定时任务时间")
	private Long seconds;
	/**
	 * 任务状态 0 尚未推送 1 已完成
	 */
	@ApiModelProperty(value = "任务状态 0 尚未推送 1 已完成 ")
	private Integer status;


}
