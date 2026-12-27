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
import org.springblade.common.json.BigDecimalToStringSerialize;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 直播獎金池实体类
 *
 * @author BladeX
 * @since 2022-11-14
 */
@Data
@TableName("im_live_bonus_pool")
@ApiModel(value = "LiveBonusPool对象", description = "直播獎金池")
public class LiveBonusPool implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 標題
	 */
	@ApiModelProperty(value = "標題")
	private String title;
	/**
	 * 圖標
	 */
	@ApiModelProperty(value = "圖標")
	private String icon;
	/**
	 * 初始金額
	 */
	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "初始金額")
	private BigDecimal initialMoney;
	/**
	 * 獎金池金額
	 */
	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "獎金池金額")
	private BigDecimal bonusPoolMoney;
	/**
	 * 狀態 0 禁用 1啟用
	 */
	@ApiModelProperty(value = "狀態 0 禁用 1啟用")
	private Integer status;
	/**
	 * 上榜門檻
	 */
	@ApiModelProperty(value = "上榜門檻")
	private Long rankThreshold;
	/**
	 * 中獎規則
	 */
	@ApiModelProperty(value = "中獎規則")
	private String winRule;
	/**
	 * 未中獎動畫
	 */
	@ApiModelProperty(value = "未中獎動畫")
	private String loseAnimation;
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
	private LocalDateTime createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private LocalDateTime updateTime;

}
