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
package org.springblade.im.operation.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * App版本实体类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Data
@TableName("im_version")
@ApiModel(value = "Version对象", description = "App版本")
public class Version implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	private String versions;
	private String content;
	private Integer device;
	private String url;
	private String file;
	@TableField("fileSize")
	private Integer fileSize;
	/**
	 * 需要更新
	 */
	@ApiModelProperty(value = "需要更新")
	@TableField("isUpdate")
	private Integer isUpdate;
	/**
	 * 1:强制升级 0:不强制升级
	 */
	@ApiModelProperty(value = "1:强制升级 0:不强制升级")
	private Integer upgrade;

	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private String operator;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@TableField(value = "createTime", fill = FieldFill.INSERT)
	private LocalDateTime createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private LocalDateTime updateTime;

	@ApiModelProperty(value = "平台 0 APP 1 WEB")
	private Integer platform;
}
