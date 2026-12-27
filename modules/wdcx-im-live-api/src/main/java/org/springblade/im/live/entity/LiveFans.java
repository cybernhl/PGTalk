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
package org.springblade.im.live.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 实体类
 *
 * @author BladeX
 * @since 2021-01-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_live_fans")
@ApiModel(value = "LiveFans对象", description = "LiveFans对象")
public class LiveFans implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 主播Id
	 */
	@ApiModelProperty(value = "主播Id")
	private Long liveUserId;
	/**
	 * 粉丝Id
	 */
	@ApiModelProperty(value = "粉丝Id")
	private Long fansUserId;
	/**
	 * 关注事件
	 */
	@ApiModelProperty(value = "关注事件")
	private LocalDateTime subscribeTime;
	/**
	 * 0: 取消关注，1：关注
	 */
	@ApiModelProperty(value = "0: 取消关注，1：关注")
	private Boolean isSubscribe;
	/**
	 *  0: 不提醒，1：提醒
	 */
	@ApiModelProperty(value = " 0: 不提醒，1：提醒")
	private Boolean isReceiveMsg;


}
