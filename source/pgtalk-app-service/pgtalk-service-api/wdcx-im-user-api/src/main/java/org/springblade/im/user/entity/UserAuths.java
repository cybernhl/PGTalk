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
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用户第三方授权记录实体类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Data
@TableName("im_user_auths")
@ApiModel(value = "UserAuths对象", description = "用户第三方授权记录")
public class UserAuths implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用户Id
	 */
	@ApiModelProperty(value = "用户Id")
	private Long userId;
	/**
	 * 第三方类型：qq、微信、微博
	 */
	@ApiModelProperty(value = "第三方类型：qq、微信、微博")
	private String type;
	/**
	 * 第三方应用身份唯一标识 即其在第三方的id
	 */
	@ApiModelProperty(value = "第三方应用身份唯一标识 即其在第三方的id")
	private String identifier;

	/**
	 * 第三方账号
	 */
	private String account;

	/**
	 * 绑定时间
	 */
	private LocalDateTime bindTime;

	/**
	 * 扩展数据
	 */
	private String extendData;


}
