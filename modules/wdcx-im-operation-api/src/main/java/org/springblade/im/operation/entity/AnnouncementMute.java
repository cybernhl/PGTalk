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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 公告勿擾实体类
 *
 * @author BladeX
 * @since 2021-12-01
 */
@Data
@TableName("im_announcement_mute")
@ApiModel(value = "AnnouncementMute对象", description = "公告勿擾")
public class AnnouncementMute implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用戶ID
	 */
	@ApiModelProperty(value = "用戶ID")
	private Long userId;
	/**
	 * 公告類型
	 */
	@ApiModelProperty(value = "公告類型")
	private Integer announcementType;
	/**
	 * 訂閱狀態 0 訂閱但勿擾 1 訂閱並接收消息 2 取消訂閱並勿擾
	 */
	@ApiModelProperty(value = "訂閱狀態 0 訂閱但勿擾 1 訂閱並接收消息 2 取消訂閱並勿擾")
	private Integer mute;


}
