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
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 声聊记录实体类
 *
 * @author BladeX
 * @since 2021-03-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_voice_chat_record")
@ApiModel(value = "VoiceChatRecord对象", description = "声聊记录")
public class VoiceChatRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 主播id
	 */
	@ApiModelProperty(value = "主播id")
	private Long voiceUserId;
	/**
	 * 用户Id
	 */
	@ApiModelProperty(value = "用户Id")
	private Long userId;
	/**
	 * 0: 文字 1： 语音  2 :视频
	 */
	@ApiModelProperty(value = "0: 文字 1： 音频  2:视频")
	private Integer chatType;
	/**
	 * 开始时间
	 */
	@ApiModelProperty(value = "开始时间")
	private LocalDateTime startTime;
	/**
	 * 结束时间
	 */
	@ApiModelProperty(value = "结束时间")
	private LocalDateTime endTime;
	/**
	 * 消费点数
	 */
	@ApiModelProperty(value = "消费点数")
	private BigDecimal consumptionMoney;
	/**
	 * 单价
	 */
	@ApiModelProperty(value = "单价")
	private BigDecimal price;
	/**
	 * 聊天次数
	 */
	@ApiModelProperty(value = "聊天次数")
	private Integer chatCount;

	/**
	 * 订单状态： 0： 订单创建状态，1： 正在进行中，2： 已结束
	 */
	private Integer orderStatus;

	/**
	 * 创建时间
	 */
	private LocalDateTime createTime;

	/**
	 * 本次冻结账户的钱
	 */
	private BigDecimal freezeMoney;

	/**
	 * 订单号
	 */
	private String orderNumber;

	/**
	 * 结算状态 0 未结算 1 已结算
	 */
	@ApiModelProperty(value = "结算状态 0 未结算 1 已结算")
	private Integer withdrawStatus;
}
