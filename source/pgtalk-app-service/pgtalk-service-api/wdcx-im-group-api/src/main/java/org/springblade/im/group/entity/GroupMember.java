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

/**
 * 群组成员实体类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_group_member")
@ApiModel(value = "GroupMember对象", description = "群组成员")
public class GroupMember implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 群组id
	 */
	@ApiModelProperty(value = "群组id")
	@TableField("groupId")
	private Long groupId;
	/**
	 * 成员id
	 */
	@ApiModelProperty(value = "成员id")
	@TableField("userId")
	private Long userId;
	@TableField("markName")
	private String markName;
	/**
	 * 成员角色1群主2管理员3普通成员
	 */
	@ApiModelProperty(value = "成员角色1群主2管理员3普通成员")
	private Integer role;
	@TableField("creatorId")
	private Long creatorId;
	@TableField("createTime")
	private Long createTime;
	/**
	 * 1接收提示0不接收提示
	 */
	@ApiModelProperty(value = "1接收提示0不接收提示")
	@TableField("receiveTip")
	private Integer receiveTip;
	/**
	 * 0未审核1已审核
	 */
	@ApiModelProperty(value = "0未审核1已审核")
	@TableField("isAccept")
	private Integer isAccept;
	private String bgurl;
	/**
	 * 禁言时间
	 */
	@ApiModelProperty(value = "禁言时间")
	private Long silence;
	/**
	 * 自定义扩展字段
	 */
	@ApiModelProperty(value = "自定义扩展字段")
	private String ext;
	/**
	 * 加群方式 0 邀请入群  1 群号搜索  2 扫码加群
	 */
	@ApiModelProperty(value = "加群方式 0 邀请入群  1 群号搜索  2 扫码加群")
	@TableField("joinType")
	private Integer joinType;
	/**
	 * 推荐用户ID
	 */
	@ApiModelProperty(value = "推荐用户ID")
	@TableField("fuserId")
	private Long fuserId;
	/**
	 * 是否开启签到 1-是 0-否
	 */
	@ApiModelProperty(value = "是否开启签到 1-是 0-否")
	@TableField("isSign")
	private Integer isSign;


}
