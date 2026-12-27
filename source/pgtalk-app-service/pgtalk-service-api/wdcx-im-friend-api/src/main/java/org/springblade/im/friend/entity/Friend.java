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
package org.springblade.im.friend.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import org.springblade.core.mp.base.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.io.Serializable;
import java.util.Date;

/**
 * 好友列表实体类
 *
 * @author Tyd
 * @since 2020-03-16
 */
@Data
@TableName("im_friend")
@ApiModel(value = "Friend对象", description = "好友列表")
public class Friend  implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	@TableField("userId")
	private Long userId;
	/**
	 * 好友id
	 */
	@ApiModelProperty(value = "好友id")
	@TableField("friendId")
	private Long friendId;
	/**
	 * 备注名称
	 */
	@ApiModelProperty(value = "备注名称")
	private String remark;
	@TableField("createrId")
	private Long createrId;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@TableField("createTime")
	private Long createTime;
	/**
	 * 0不是黑名单1黑名单
	 */
	@ApiModelProperty(value = "0不是黑名单1黑名单")
	@TableField("isBlack")
	private Integer isBlack;
	/**
	 * 0单向1双向
	 */
	@ApiModelProperty(value = "0单向1双向")
	@TableField("isFriend")
	private Integer isFriend;
	/**
	 * 1接收提示0不接收提示
	 */
	@ApiModelProperty(value = "1接收提示0不接收提示")
	@TableField("receiveTip")
	private Integer receiveTip;
	/**
	 * 好友聊天背景
	 */
	@ApiModelProperty(value = "好友聊天背景")
	private String bgurl;
	/**
	 * 好友的朋友圈 1看 0 不看
	 */
	@ApiModelProperty(value = "好友的朋友圈 1看 0 不看")
	@TableField("feedPriv")
	private Integer feedPriv;
	/**
	 * 我的朋友圈对好友权限 0 不可看 1可看
	 */
	@ApiModelProperty(value = "我的朋友圈对好友权限 0 不可看 1可看")
	@TableField("ufeedPriv")
	private Integer ufeedPriv;
	/**
	 * 分组id
	 */
	@ApiModelProperty(value = "分组id")
	private Long groupid;
	/**
	 * 是否星标好友 1：是 0：不是
	 */
	@ApiModelProperty(value = "是否星标好友 1：是 0：不是")
	@TableField("isStarFriend")
	private Integer isStarFriend;
	/**
	 * 阅后即焚开启状态 0 未开启  1 开启
	 */
	@ApiModelProperty(value = "阅后即焚开启状态 0 未开启  1 开启")
	private Integer snapchat;
	/**
	 * 截屏通知开启状态 0 关闭 1 开启
	 */
	@ApiModelProperty(value = "截屏通知开启状态 0 关闭 1 开启")
	private Integer screen;
}
