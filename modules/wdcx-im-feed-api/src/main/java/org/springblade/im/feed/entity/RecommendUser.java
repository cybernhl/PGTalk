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
package org.springblade.im.feed.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 名人堂实体类
 *
 * @author BladeX
 * @since 2021-04-15
 */
@Data
@TableName("im_recommend_user")
@ApiModel(value = "RecommendUser对象", description = "名人堂")
@Accessors(chain = true)
public class RecommendUser implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用户Id
	 */
	@ApiModelProperty(value = "用户Id")
	private Long userId;
	/**
	 * 加入时间
	 */
	@ApiModelProperty(value = "加入时间")
	@TableField(fill = FieldFill.INSERT)
	private LocalDateTime createTime;
	/**
	 * 修改时间
	 */
	@ApiModelProperty(value = "修改时间")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private LocalDateTime updateTime;
	/**
	 * 修改人
	 */
	@ApiModelProperty(value = "修改人")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private String operator;
	/**
	 * 排序
	 */
	@ApiModelProperty(value = "排序")
	private Integer sequence;
	/**
	 * 0 禁用 1 启用
	 */
	@ApiModelProperty(value = "0 禁用 1 启用")
	private Integer status;

	/**
	 * 官方账号标識
	 */
	@ApiModelProperty(value = "官方账号标識")
	private Integer isOfficialStar;
}
