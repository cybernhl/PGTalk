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

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 群组成员变更日志实体类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Data
@TableName("im_group_member_log")
@ApiModel(value = "GroupMemberLog对象", description = "群组成员变更日志")
public class GroupMemberLog implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	* 群组成员变更日志表
	*/
		@ApiModelProperty(value = "群组成员变更日志表")
		@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	* 用户ID
	*/
		@ApiModelProperty(value = "用户ID")
		@TableField("userId")
	private Long userId;
	/**
	* 群ID
	*/
		@ApiModelProperty(value = "群ID")
		@TableField("groupId")
	private Long groupId;
	/**
	* 操作者
	*/
		@ApiModelProperty(value = "操作者")
		@TableField("operatorId")
	private Long operatorId;
	/**
	* 日志类型 0 加入群组 1 退出群组
	*/
		@ApiModelProperty(value = "日志类型 0 加入群组 1 退出群组")
		@TableField("opeType")
	private Integer opeType;
	/**
	* 子类型 ( 加入群的方式 0 邀请入群  1 群号搜索  2 扫码加群) （退出群组方式 0 主动退出 1 被踢出）
	*/
		@ApiModelProperty(value = "子类型 ( 加入群的方式 0 邀请入群  1 群号搜索  2 扫码加群) （退出群组方式 0 主动退出 1 被踢出）")
		@TableField("subType")
	private Integer subType;
	/**
	* 创建时间
	*/
		@ApiModelProperty(value = "创建时间")
		@TableField("createTime")
	private Long createTime;


}
