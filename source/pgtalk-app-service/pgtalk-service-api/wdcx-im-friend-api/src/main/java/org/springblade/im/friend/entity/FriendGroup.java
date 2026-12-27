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

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 好友分组实体类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Data
@TableName("im_friend_group")
@ApiModel(value = "FriendGroup对象", description = "好友分组")
public class FriendGroup implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	* 好友分组表
	*/
		@ApiModelProperty(value = "好友分组表")
		@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	@TableField("userId")
	private Long userId;
	/**
	* 分组名称
	*/
		@ApiModelProperty(value = "分组名称")
		private String name;
	/**
	* 分组排序
	*/
		@ApiModelProperty(value = "分组排序")
		private Integer sort;
	@TableField("createTime")
	private Long createTime;
	@TableField("createTimestamp")
	private LocalDateTime createTimestamp;
	/**
	* 默认分组标记
	*/
		@ApiModelProperty(value = "默认分组标记")
		private Integer isdefault;


}
