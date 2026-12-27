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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 遊戲活动抽奖记录实体类
 *
 * @author BladeX
 * @since 2022-11-01
 */
@Data
@TableName("im_game_activity_record")
@ApiModel(value = "GameActivityRecord对象", description = "遊戲活动抽奖记录")
public class GameActivityRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;
	/**
	 * 遊戲id
	 */
	@ApiModelProperty(value = "遊戲id")
	private Long gameId;
	/**
	 * 活动名
	 */
	@ApiModelProperty(value = "活动名")
	private String activityName;
	/**
	 * 分數
	 */
	@ApiModelProperty(value = "分數")
	private Integer score;
	/**
	 * 遊戲時長
	 */
	@ApiModelProperty(value = "遊戲時長")
	private Integer gameTime;
	/**
	 * 貨幣類型
	 */
	@ApiModelProperty(value = "貨幣類型 0:PGP  1:PT 2钻石")
	private Integer currencyType;
	/**
	 * 獎品ID
	 */
	@ApiModelProperty(value = "獎品ID")
	private Long prizeId;
	/**
	 * 獎品名
	 */
	@ApiModelProperty(value = "獎品名")
	private String prizeName;
	/**
	 * 数量
	 */
	@ApiModelProperty(value = "数量")
	private BigDecimal amount;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private LocalDateTime createTime;
	/**
	 * 修改时间
	 */
	@ApiModelProperty(value = "修改时间")
	private LocalDateTime updateTime;


}
