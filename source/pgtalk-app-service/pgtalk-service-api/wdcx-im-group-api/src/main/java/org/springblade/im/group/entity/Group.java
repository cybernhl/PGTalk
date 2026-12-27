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
package org.springblade.im.group.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 群组实体类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_group")
@ApiModel(value = "Group对象", description = "群组")
public class Group implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 名称
	 */
	@ApiModelProperty(value = "名称")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	@TableField("name")
	private String name;
	/**
	 * 描述
	 */
	@ApiModelProperty(value = "描述")
	@TableField("descriptions")
	private String descriptions;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	@TableField("detail")
	private String detail;
	/**
	 * 头像class或者url
	 */
	@ApiModelProperty(value = "头像class或者url")
	@TableField("headUrl")
	private String headUrl;
	@TableField("createrId")
	private Long createrId;
	@TableField("createTime")
	private Long createTime;
	/**
	 * 加群 验证 0-无需验证 1 需要验证消息  2 需要回答问题并由管理员审核 3 需要正确回答问题 4 只允许群成员邀请 5 不允许任何人加入 6 付费加群
	 */
	@ApiModelProperty(value = "加群 验证 0-无需验证 1 需要验证消息  2 需要回答问题并由管理员审核 3 需要正确回答问题 4 只允许群成员邀请 5 不允许任何人加入 6 付费加群  ")
	@TableField("joinStatus")
	private Integer joinStatus;
	@TableField("question")
	private String question;
	@TableField("answer")
	private String answer;
	@TableField("fee")
	private BigDecimal fee;
	@TableField("level")
	private Integer level;
	/**
	 * 到期时间
	 */
	@ApiModelProperty(value = "到期时间")
	@TableField("expire")
	private Long expire;
	/**
	 * 开通机器人---1：开通 0：未开通
	 */
	@ApiModelProperty(value = "开通机器人---1：开通 0：未开通")
	@TableField("robot")
	private Integer robot;
	/**
	 * 群组欢迎语
	 */
	@ApiModelProperty(value = "群组欢迎语")
	@TableField("welcome")
	private String welcome;
	/**
	 * 是否设置欢迎语 0 未设置 1 已设置
	 */
	@ApiModelProperty(value = "是否设置欢迎语 0 未设置 1 已设置")
	@TableField("isset")
	private Integer isset;
	/**
	 * 全体禁言
	 */
	@ApiModelProperty(value = "全体禁言")
	@TableField("isSilence")
	private Integer isSilence;
	/**
	 * 群主消息置顶
	 */
	@ApiModelProperty(value = "群主消息置顶")
	@TableField("msgTop")
	private Integer msgTop;
	/**
	 * 是否开启签到  0-否 1-是
	 */
	@ApiModelProperty(value = "是否开启签到  0-否 1-是")
	@TableField("isSign")
	private Integer isSign;
	/**
	 * 阅后即焚开启状态 0 未开启  1 开启
	 */
	@ApiModelProperty(value = "阅后即焚开启状态 0 未开启  1 开启")
	@TableField("snapchat")
	private Integer snapchat;
	/**
	 * 普通成员查看资料状态 0 关闭 1 开启
	 */
	@ApiModelProperty(value = "普通成员查看资料状态 0 关闭 1 开启")
	@TableField("memViewStatus")
	private Integer memViewStatus;
	/**
	 * 截屏通知开启状态 0 关闭 1 开启
	 */
	@ApiModelProperty(value = "截屏通知开启状态 0 关闭 1 开启")
	@TableField("screen")
	private Integer screen;
	/**
	 * 群成员邀请入群审核开关  0 关闭  1 开启
	 */
	@ApiModelProperty(value = "群成员邀请入群审核开关  0 关闭  1 开启")
	@TableField("inviteAuth")
	private Integer inviteAuth;
	/**
	 * 随机红包类型 0 普通随机红包 1 牛牛红包不翻倍 2 牛牛翻倍
	 */
	@ApiModelProperty(value = "随机红包类型 0 普通随机红包 1 牛牛红包不翻倍 2 牛牛翻倍")
	@TableField("redType")
	private Integer redType;
	/**
	 * 扫雷赔率
	 */
	@ApiModelProperty(value = "扫雷赔率")
	@TableField("redBouns")
	private BigDecimal redBouns;

	/**
	 * 是否開啓公開搜索
	 */
	@ApiModelProperty(value = "0 關閉 1 開啓")
	@TableField("isPublicSearch")
	private Integer isPublicSearch;
}
