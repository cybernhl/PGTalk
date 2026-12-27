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
package org.springblade.im.user.entity;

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
 * 用户设置扩展实体类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_user_setting")
@ApiModel(value = "UserSetting对象", description = "用户设置扩展")
public class UserSetting implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	@TableField("userId")
	private Long userId;
	/**
	 * 聊天气泡皮肤
	 */
	@ApiModelProperty(value = "聊天气泡皮肤")
	@TableField("msgSkin")
	private String msgSkin;
	/**
	 * 聊天皮肤
	 */
	@ApiModelProperty(value = "聊天皮肤")
	private String skin;
	/**
	 * 赠送金币数量
	 */
	@ApiModelProperty(value = "赠送金币数量")
	@TableField("giftGoldCount")
	private Long giftGoldCount;
	/**
	 * 等级
	 */
	@ApiModelProperty(value = "等级")
	private Integer level;
	/**
	 * 收益
	 */
	@ApiModelProperty(value = "收益")
	private BigDecimal income;
	/**
	 * 持有金币数量
	 */
	@ApiModelProperty(value = "持有金币数量")
	@TableField("goldCount")
	private Long goldCount;
	/**
	 * 会员标记
	 */
	@ApiModelProperty(value = "会员标记")
	private Integer vip;
	/**
	 * 会员类型   1 7天体验会员 2 包月会员 3 年费会员
	 */
	@ApiModelProperty(value = "会员类型   1 7天体验会员 2 包月会员 3 年费会员  ")
	@TableField("vipType")
	private Integer vipType;
	/**
	 * 会员到期时间
	 */
	@ApiModelProperty(value = "会员到期时间")
	@TableField("vipExpire")
	private Long vipExpire;
	/**
	 * 会员经验
	 */
	@ApiModelProperty(value = "会员经验")
	@TableField("vipExp")
	private Long vipExp;
	private Integer isvip;
	/**
	 * 1:简体中文 2:英语 3:日语 4:韩语
	 */
	@ApiModelProperty(value = "1:简体中文 2:英语 3:日语 4:韩语")
	private Integer language;
	/**
	 * 1:开启消息提醒 2:关闭消息提醒
	 */
	@ApiModelProperty(value = "1:开启消息提醒 2:关闭消息提醒")
	@TableField("msgCall")
	private Integer msgCall;
	/**
	 * 用户活跃值
	 */
	@ApiModelProperty(value = "用户活跃值")
	@TableField("activeValue")
	private BigDecimal activeValue;
	/**
	 * 二维码找到我开启状态
	 */
	@ApiModelProperty(value = "二维码找到我开启状态")
	@TableField("searchQrcode")
	private Integer searchQrcode;
	/**
	 * 用户戳一戳（震一震）开关 0 关闭 1开启
	 */
	@ApiModelProperty(value = "用户戳一戳（震一震）开关 0 关闭 1开启")
	@TableField("isRock")
	private Integer isRock;
	/**
	 * 是否显示在附近的人 开关 0 关闭 1开启
	 */
	@ApiModelProperty(value = "是否显示在附近的人 开关 0 关闭 1开启")
	@TableField("nearbyShow")
	private Integer nearbyShow;

	/**
	 * 是否開啓勿擾模式
	 */
	@ApiModelProperty(value = "是否開啓勿擾模式 0 关闭 1开启")
	@TableField("is_turn_on_do_not_disturb")
	private Integer isTurnOnDoNotDisturb;

	/**
	 * 勿擾模式規則
	 */
	@ApiModelProperty(value = "勿擾模式規則", example = "09:00-22:00")
	@TableField("turn_on_do_not_disturb_rule")
	private String turnOnDoNotDisturbRule;

	/**
	 * 是否開啓查看粉絲列表
	 */
	@ApiModelProperty(value = "是否開啓查看粉絲列表  0 關閉 1 開啓")
	@TableField("is_fans_show")
	private Integer isFansShow;

	/**
	 * 自動使用優惠折扣 0 否 1 是
	 */
	@ApiModelProperty(value = "自動使用優惠折扣 0 否 1 是")
	private Integer autoUseDiscount;
	/**
	 * 自動登出時間（分）
	 */
	@ApiModelProperty(value = "自動登出時間（分）")
	private Integer autoLogoutTime;
}
