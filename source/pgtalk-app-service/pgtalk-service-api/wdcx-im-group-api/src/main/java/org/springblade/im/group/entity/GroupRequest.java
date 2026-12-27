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

import java.time.LocalDateTime;
import java.io.Serializable;

import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.experimental.Accessors;

/**
 * 群組邀請記錄实体类
 *
 * @author BladeX
 * @since 2022-10-26
 */
@Data
@TableName("im_group_request")
@Accessors(chain = true)
@ApiModel(value = "GroupRequest对象", description = "群組邀請記錄")
public class GroupRequest implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 群組ID
	 */
	@ApiModelProperty(value = "群組ID")
	private Long groupId;
	/**
	 * 用戶ID
	 */
	@ApiModelProperty(value = "用戶ID")
	private Long userId;
	/**
	 * 好友ID
	 */
	@ApiModelProperty(value = "好友ID")
	private Long friendId;
	/**
	 * 創建時間
	 */
	@ApiModelProperty(value = "創建時間")
	private LocalDateTime createTime;
	/**
	 * 邀請消息
	 */
	@ApiModelProperty(value = "邀請消息")
	private String applyMsg;

}
