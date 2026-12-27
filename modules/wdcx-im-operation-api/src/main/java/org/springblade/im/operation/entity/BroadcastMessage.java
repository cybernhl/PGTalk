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
package org.springblade.im.operation.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 广播消息管理实体类
 *
 * @author BladeX
 * @since 2021-03-31
 */
@Data
@TableName("im_broadcast_message")
@ApiModel(value = "BroadcastMessage对象", description = "广播消息管理")
public class BroadcastMessage implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	private Long id;
	/**
	 * 标题
	 */
	@ApiModelProperty(value = "标题")
	private String title;
	/**
	 * 内容
	 */
	@ApiModelProperty(value = "内容")
	private String content;
	/**
	 * 发布状态 0 未发布 1发布
	 */
	@ApiModelProperty(value = "发布状态 0 未发布 1发布 2 取消")
	private Integer publishFlag;
	/**
	 * 发布时间
	 */
	@ApiModelProperty(value = "发布时间")
	private Date publishTime;
	/**
	 * 0： 即刻发送，1： 预约发送
	 */
	@ApiModelProperty(value = "0： 即刻发送，1： 预约发送")
	private Integer sendType;
	/**
	 * 预约发送时间
	 */
	@ApiModelProperty(value = "预约发送时间")
	private Date sendTime;
	/**
	 * 发送状态：0： 未发送，1： 已发送
	 */
	@ApiModelProperty(value = "发送状态：0： 未发送，1： 已发送")
	private Integer status;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private String operator;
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
