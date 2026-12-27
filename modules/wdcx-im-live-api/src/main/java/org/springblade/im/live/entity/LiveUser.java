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
 * 主播实体类
 *
 * @author BladeX
 * @since 2021-01-19
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_live_user")
@ApiModel(value = "LiveUser对象", description = "主播")
public class LiveUser implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;
	/**
	 * 主播Id
	 */
	@ApiModelProperty(value = "主播Id")
	private Long userId;
	/**
	 * 用户昵称
	 */
	@ApiModelProperty(value = "用户昵称")
	private String userName;
	/**
	 * 简介
	 */
	@ApiModelProperty(value = "简介")
	private String introduction;
	/**
	 * 联系电话
	 */
	@ApiModelProperty(value = "联系电话")
	private String telephone;
	/**
	 * 提交时间
	 */
	@ApiModelProperty(value = "提交时间")
	private LocalDateTime createTime;
	/**
	 * 审核状态
	 */
	@ApiModelProperty(value = "审核状态")
	private Integer auditStatus;
	/**
	 * 审核时间
	 */
	@ApiModelProperty(value = "审核时间")
	private LocalDateTime auditTime;
	/**
	 * 处理人
	 */
	@ApiModelProperty(value = "处理人")
	private String operator;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

	/**
	 * 手续费
	 */
	@ApiModelProperty(value = "手续费神")
	private BigDecimal handlingFee;

	/**
	 * facebook
	 */
	@ApiModelProperty(value = "facebook")
	private String facebookUrl;

	/**
	 * youtube
	 */
	@ApiModelProperty(value = "youtube")
	private String youtubeUrl;

	/**
	 * instagram
	 */
	@ApiModelProperty(value = "instagram")
	private String instagramUrl;

	/**
	 * 其他链接
	 */
	@ApiModelProperty(value = "其他链接")
	private String otherSocialUrl;

	/**
	 * 直播影片
	 */
	@ApiModelProperty(value = "直播影片")
	private String liveAudio;

	/**
	 * 直播链接
	 */
	@ApiModelProperty(value = "直播链接")
	private String liveUrl;

	/**
	 * 代理商
	 */
	@ApiModelProperty(value = "代理商")
	private Long agentId;

	/**
	 * 是否显示 1： 是 0 否
	 */
	@ApiModelProperty(value = "是否显示 1： 是 0 否")
	private String isShow;

	@ApiModelProperty(value = "排序")
	private Integer sort;

}
