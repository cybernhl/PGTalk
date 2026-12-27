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
package org.springblade.im.live.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 声聊主播视图实体类
 *
 * @author BladeX
 * @since 2021-03-23
 */
@Data
public class VoiceChatUserAppVO {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "昵称")
	private String nickName;
	@ApiModelProperty("记录id")
	private String id;
	@ApiModelProperty("用户Id")
	private long userId;
	@ApiModelProperty("主播Id")
	private long voiceUserId;
	@ApiModelProperty("封面")
	private String cover;
	@ApiModelProperty("聊天状态：0: 休息 1： 在线 2:： 忙碌")
	private int chatStatus;
	@ApiModelProperty("是否开启文字")
	private String openText;
	@ApiModelProperty("文字聊天价格")
	private BigDecimal textPrice;
	@ApiModelProperty("是否开启视频")
	private int openVideo;
	@ApiModelProperty("视讯通话价格")
	private BigDecimal videoPrice;
	@ApiModelProperty("视频封面")
	private String videoCover;
	@ApiModelProperty("是否开启音频")
	private String openAudio;
	@ApiModelProperty("音频通话价格")
	private BigDecimal audioPrice;
	@ApiModelProperty("音频时长")
	private String audioTime;
	@ApiModelProperty("视频时长")
	private String videoTime;
	@ApiModelProperty("视频地址")
	private String videoUrl;
	@ApiModelProperty("音频地址")
	private String audioUrl;
	@ApiModelProperty("个人介绍")
	private String introduce;
	@ApiModelProperty("是否追踪, 0: 未追踪，1： 已追踪")
	private int subscribeStatus;
	@ApiModelProperty("余额")
	private BigDecimal balance;
	@ApiModelProperty("头像")
	private String headUrl;
	@ApiModelProperty("最后一条消息")
	private String lastMsg;
	@ApiModelProperty("时间")
	private String lastTime;
	@ApiModelProperty("新消息数量")
	private int msgCount;
	@ApiModelProperty("置顶时间")
	private long topTime;
	@ApiModelProperty("昨日营收")
	private BigDecimal yesterdayIncome;
	@ApiModelProperty("排序")
	private Integer sort;
	@ApiModelProperty(value = "官方账号标识 0 否 1 是")
	private Integer isOfficialStar;
}
