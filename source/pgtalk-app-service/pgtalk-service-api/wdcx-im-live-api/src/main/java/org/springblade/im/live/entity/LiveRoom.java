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
 * 直播间实体类
 *
 * @author BladeX
 * @since 2021-01-19
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_live_room")
@ApiModel(value = "LiveRoom对象", description = "直播间")
public class LiveRoom implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 直播房间id
	 */
	@ApiModelProperty(value = "直播房间id")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 主播id
	 */
	@ApiModelProperty(value = "主播id")
	private Long userId;
	/**
	 * 主播昵称
	 */
	@ApiModelProperty(value = "主播昵称")
	private String userName;
	/**
	 * 主播状态 1：正常 0：禁播
	 */
	@ApiModelProperty(value = "主播状态 1：正常 0：禁播")
	private Integer userStatus;
	/**
	 * 房间状态 1：直播中 0：休息中
	 */
	@ApiModelProperty(value = "房间状态 1：直播中 0：休息中")
	private Integer roomStatus;
	/**
	 * 直播状态 1：正在直播，0：已结束
	 */
	@ApiModelProperty(value = "直播状态 1：正在直播，0：已结束")
	private Integer liveStatus;
	/**
	 * 总的观看人数
	 */
	@ApiModelProperty(value = "总的观看人数")
	private Long totalViewer;
	/**
	 * 直播类型id
	 */
	@ApiModelProperty(value = "直播类型id")
	private Integer liveClassifyId;
	/**
	 * 房间类型 0: 普通，1：密码：2：付费
	 */
	@ApiModelProperty(value = "房间类型 0: 普通，1：密码：2：付费")
	private Integer roomType;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private LocalDateTime createTime;
	/**
	 * 封面
	 */
	@ApiModelProperty(value = "封面")
	private String bgImg;
	/**
	 * 封面缩略图
	 */
	@ApiModelProperty(value = "封面缩略图")
	private String coverThumbnail;
	/**
	 * 标题
	 */
	@ApiModelProperty(value = "标题")
	private String title;
	/**
	 * 修改时间
	 */
	@ApiModelProperty(value = "修改时间")
	private LocalDateTime updateTime;
	/**
	 * 修改人
	 */
	@ApiModelProperty(value = "修改人")
	private String operator;
	/**
	 * 规则id
	 */
	@ApiModelProperty(value = "规则id")
	private String ruleId;

	/**
	 * 直播带货地址
	 */
	@ApiModelProperty(value = "直播带货地址")
	private String buyUrl;

	/**
	 * 商品封面
	 */
	@ApiModelProperty(value = "商品封面")
	private String goodImg;

	/**
	 * 房间密码
	 */
	@ApiModelProperty(value = "房间密码")
	private String roomPwd;

	/**
	 * 付费费用
	 */
	@ApiModelProperty(value = "付费费用")
	private BigDecimal payMoney;

	/**
	 *  随机字符串
	 */
	@ApiModelProperty(value = "随机字符串")
	private String roomSalt;

	/**
	 * 演唱會ID
	 */
	@ApiModelProperty(value = "演唱會ID")
	private Long concertId;

	/**
	 * 演唱會場次ID
	 */
	@ApiModelProperty(value = "演唱會場次ID")
	private Long scheduleId;

	/**
	 * 开启鑒黃 0 否 1 是
	 */
	@ApiModelProperty(value = "是否开启鑒黃 0 否 1 是")
	private Integer openDetectYellow;

}
