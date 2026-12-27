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
 * 直播记录实体类
 *
 * @author BladeX
 * @since 2021-01-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_live_room_record")
@ApiModel(value = "LiveRoomRecord对象", description = "直播记录")
public class LiveRoomRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 记录Id
	 */
	@ApiModelProperty(value = "记录Id")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 直播房间id
	 */
	@ApiModelProperty(value = "直播房间id")
	private Long roomId;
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
	 * 成就值
	 */
	@ApiModelProperty(value = "成就值")
	private Long totalViewer;
	/**
	 * 观众人数
	 */
	@ApiModelProperty(value = "观看人数")
	private Integer audienceCount;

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
	 * 标题
	 */
	@ApiModelProperty(value = "标题")
	private String title;
	/**
	 * 结束时间
	 */
	@ApiModelProperty(value = "结束时间")
	private LocalDateTime finishTime;
	/**
	 * 付费费用
	 */
	@ApiModelProperty(value = "付费费用")
	private BigDecimal payMoney;
	/**
	 * 总消费金额
	 */
	@ApiModelProperty(value = "总消费Pgp")
	private BigDecimal consumptionMoney;

	/**
	 * 总消费钻石
	 */
	@ApiModelProperty(value = "总消费钻石")
	private BigDecimal consumptionDiamond;
	/**
	 * 打赏人数
	 */
	@ApiModelProperty(value = "打赏人数 ")
	private Integer consumptionUserCount;

	@ApiModelProperty(value = "是否结束 ")
	private Boolean isFinish;

	/**
	 * 录屏地址
	 */
	@ApiModelProperty(value = "录屏地址")
	private String recordingUrl;

	/**
	 * 录屏尺寸
	 */
	@ApiModelProperty(value = "录屏尺寸")
	private String recordingSize;

	/**
	 * 直播分享地址
	 */
	@ApiModelProperty(value = "直播分享地址")
	private String shareLiveUrl;

	/**
	 * 是否已獲取歷史消息 0 否 1 是
	 */
	@ApiModelProperty(value = "是否已獲取歷史消息 0 否 1 是")
	private Integer isObtainHistoryMessage;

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
}
