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
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 声聊主播实体类
 *
 * @author BladeX
 * @since 2021-03-23
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_voice_chat_user")
@ApiModel(value = "VoiceChatUser对象", description = "声聊主播")
public class VoiceChatUser implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;
	/**
	 * 总开关
	 */
	@ApiModelProperty(value = "总开关")
	private Boolean openVoiceChat;

	/**
	 * 声聊主播ID
	 */
	@ApiModelProperty(value = "声聊主播ID")
	private Long userId;
	/**
	 * 状态 0： 禁播 1： 正常
	 */
	@ApiModelProperty(value = "状态 0： 禁播 1： 正常")
	private Integer userStatus;
	/**
	 * 加入时间
	 */
	@ApiModelProperty(value = "加入时间")
	@TableField(fill = FieldFill.INSERT)
	private Date createTime;
	/**
	 * 平台佣金
	 */
	@ApiModelProperty(value = "平台佣金")
	private BigDecimal platformCommission;
	/**
	 * 是否推荐 0： 否 1： 是
	 */
	@ApiModelProperty(value = "是否推荐 0： 否 1： 是")
	private Integer isRecommend;
	/**
	 * 封面
	 */
	@ApiModelProperty(value = "封面")
	private String cover;
	/**
	 * 是否开启文字
	 */
	@ApiModelProperty(value = "是否开启文字")
	private Boolean openText;
	/**
	 * 文字聊天价格
	 */
	@ApiModelProperty(value = "文字聊天价格")
	private BigDecimal textPrice;
	/**
	 * 是否开启视频
	 */
	@ApiModelProperty(value = "是否开启视频")
	private Boolean openVideo;
	/**
	 * 影片
	 */
	@ApiModelProperty(value = "影片")
	private String videoUrl;
	/**
	 * 影片封面
	 */
	@ApiModelProperty(value = "影片封面")
	private String videoCover;
	/**
	 * 视讯通话价格
	 */
	@ApiModelProperty(value = "视讯通话价格")
	private BigDecimal videoPrice;
	/**
	 * 是否开启音频
	 */
	@ApiModelProperty(value = "是否开启音频")
	private Boolean openAudio;
	/**
	 * 音频
	 */
	@ApiModelProperty(value = "音频")
	private String audioUrl;
	/**
	 * 音频通话价格
	 */
	@ApiModelProperty(value = "音频通话价格")
	private BigDecimal audioPrice;
	/**
	 * 追踪人数
	 */
	@ApiModelProperty(value = "追踪人数")
	private Integer fansUserCount;
	/**
	 * 个人简介
	 */
	@ApiModelProperty(value = "个人简介")
	private String introduce;
	/**
	 * 欢迎语
	 */
	@ApiModelProperty(value = "欢迎语")
	private String welcomeMsg;
	/**
	 * 结束语
	 */
	@ApiModelProperty(value = "结束语")
	private String finishMsg;
	/**
	 * 修改人
	 */
	@ApiModelProperty(value = "修改人")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private String operator;
	/**
	 * 修改时间
	 */
	@ApiModelProperty(value = "修改时间")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private Date updateTime;
	/**
	 * 昨日营收
	 */
	@ApiModelProperty(value = "昨日营收")
	private BigDecimal yesterdayIncome;
	/**
	 * 推荐时间
	 */
	@ApiModelProperty(value = "推荐时间")
	private LocalDateTime recommendTime;

	/**
	 * "禁播原因"
	 */
	@ApiModelProperty(value = "禁播原因")
	private String failureReason;

	/**
	 * 聊天状态：0: 休息 1： 在线 2:： 忙碌
	 */
	private Integer chatStatus;

	/**
	 * 音频时间
	 */
	private String audioTime;

	/**
	 * 视频时长
	 */
	private String videoTime;

	/**
	 * 代理商
	 */
	@ApiModelProperty(value = "代理商")
	private Long agentId;

	/**
	 * 排序
	 */
	@ApiModelProperty(value = "排序")
	private Integer sort;

	/**
	 * 簽約類型
	 */
	@ApiModelProperty(value = "簽約類型 0 無 1 PGTalk官方 2 經紀公司")
	private Integer signedType;

	/**
	 * 签约公司
	 */
	@ApiModelProperty(value = "签约公司")
	private String signedCompany;
}
