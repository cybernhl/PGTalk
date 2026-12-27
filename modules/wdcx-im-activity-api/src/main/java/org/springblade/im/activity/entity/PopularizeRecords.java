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
package org.springblade.im.activity.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 实体类
 *
 * @author BladeX
 * @since 2021-06-02
 */
@Data
@TableName("im_popularize_records")
@ApiModel(value = "PopularizeRecords对象", description = "PopularizeRecords对象")
public class PopularizeRecords implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用户ID
	 */
	@ApiModelProperty(value = "用户ID")
	private Long userId;
	/**
	 * 推廣賬戶ID
	 */
	@ApiModelProperty(value = "推廣賬戶ID")
	private Long popularizeUserId;
	/**
	 * 註冊時間
	 */
	@ApiModelProperty(value = "註冊時間")
	private LocalDateTime createTime;
	/**
	 * 修改時間
	 */
	@ApiModelProperty(value = "修改時間")
	private LocalDateTime updateTime;

	@TableLogic
	@ApiModelProperty(value = "是否刪除")
	private Integer isDeleted;
}
