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
 * 直播消费记录实体类
 *
 * @author BladeX
 * @since 2021-01-18
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_live_consumption_record")
@ApiModel(value = "LiveConsumptionRecord对象", description = "直播消费记录")
public class LiveConsumptionRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用户Id
	 */
	@ApiModelProperty(value = "用户Id")
	private Long userId;
	/**
	 * 单价
	 */
	@ApiModelProperty(value = "单价")
	private BigDecimal price;
	/**
	 * 总价
	 */
	@ApiModelProperty(value = "总PGP")
	private BigDecimal total;

	/**
	 * 支付金額
	 */
	@ApiModelProperty(value = "支付金額")
	private BigDecimal payAmount;

	/**
	 * 数量
	 */
	@ApiModelProperty(value = "数量")
	private Integer quantity;
	/**
	 * 主播Id
	 */
	@ApiModelProperty(value = "主播Id")
	private Long anchorId;
	/**
	 * 礼物id
	 */
	@ApiModelProperty(value = "礼物id")
	private Long giftId;
	/**
	 * 直播Id
	 */
	@ApiModelProperty(value = "直播Id")
	private Long liveId;
	/**
	 * 礼物名字
	 */
	@ApiModelProperty(value = "礼物名字")
	private String giftName;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private LocalDateTime createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	private LocalDateTime updateTime;

	/**
	 * 消费类型 0 打賞 1 付費房間 2 隨機禮物 3 活動禮物
	 */
	@ApiModelProperty(value = "消费类型 0 打賞 1 付費房間 2 隨機禮物 3 活動禮物")
	private Integer consumptionType;

	/**
	 * 貨幣類型 0 PGP 1 鑽石
	 */
	@ApiModelProperty(value = "貨幣類型 0 PGP 1 鑽石")
	private Integer currencyType;

	/**
	 * 结算状态 0 未结算 1 已结算
	 */
	@ApiModelProperty(value = "结算状态 0 未结算 1 已结算")
	private Integer withdrawStatus;

	/**
	 * 關聯禮物ID
	 */
	@ApiModelProperty(value = "關聯禮物ID")
	private Long randomGiftId;

	/**
	 * 活動ID
	 */
	@ApiModelProperty(value = "活動ID")
	private Long activityId;
}
