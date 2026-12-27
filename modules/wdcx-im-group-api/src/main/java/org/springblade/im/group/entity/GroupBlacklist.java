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
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 群组黑名单实体类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_group_blacklist")
@ApiModel(value = "GroupBlacklist对象", description = "群组黑名单")
public class GroupBlacklist implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 群黑名单表
	 */
	@ApiModelProperty(value = "群黑名单表")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 群组id
	 */
	@ApiModelProperty(value = "群组id")
	private Long groupId;
	/**
	 * 黑名单用户id
	 */
	@ApiModelProperty(value = "黑名单用户id")
	private Long userId;
	/**
	 * 拉入黑名单时间
	 */
	@ApiModelProperty(value = "拉入黑名单时间")
	private Long createTime;
}
