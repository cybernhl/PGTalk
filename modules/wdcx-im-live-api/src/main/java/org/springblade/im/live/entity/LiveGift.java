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

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springblade.common.json.BigDecimalToStringSerialize;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 直播礼物实体类
 *
 * @author BladeX
 * @since 2021-01-18
 */
@Data
@NoArgsConstructor
@TableName("im_live_gift")
@ApiModel(value = "LiveGift对象", description = "直播礼物")
public class LiveGift implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 礼物名称
	 */
	@ApiModelProperty(value = "礼物名称")
	private String name;
	/**
	 * 价值
	 */
	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "价值")
	private BigDecimal price;
	/**
	 * 礼物图标
	 */
	@ApiModelProperty(value = "礼物图标")
	private String icon;
	/**
	 * 状态 1：启用 0：未启用
	 */
	@ApiModelProperty(value = "状态 1：启用 0：未启用")
	private Integer status;
	/**
	 * 排序
	 */
	@ApiModelProperty(value = "排序")
	private Integer sort;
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
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;

	/**
	 * 礼物类型 0 普通礼物 1 全屏礼物
	 */
	@ApiModelProperty(value = "礼物类型 0 普通礼物 1 全屏礼物")
	private String giftType;

	/**
	 * 动画类型 0 GIF 1 SVGA
	 */
	@ApiModelProperty(value = "动画类型 0 GIF 1 SVGA")
	private String animationType;

	/**
	 * 动画
	 */
	@ApiModelProperty(value = "动画")
	private String animation;

	/**
	 * 货币类型 0 PGP 1 钻石
	 */
	@ApiModelProperty(value = "货币类型 0 PGP 1 钻石")
	private Integer currencyType;

	public LiveGift(Long id, String name, BigDecimal price, String giftType, String animationType, String animation) {
		this.id = id;
		this.name = name;
		this.price = price;
		this.giftType = giftType;
		this.animationType = animationType;
		this.animation = animation;
	}
}
