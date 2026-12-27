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
package org.springblade.im.third.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 应用管理实体类
 *
 * @author BladeX
 * @since 2020-09-01
 */
@Data
@TableName("im_application_manager")
@ApiModel(value = "ApplicationManager对象", description = "应用管理")
public class ApplicationManager implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 应用ID
	 */
	@ApiModelProperty(value = "应用ID")
	private String appId;
	/**
	 * 应用名称
	 */
	@ApiModelProperty(value = "应用名称")
	private String name;
	/**
	 * 系統級加密秘钥
	 */
	@ApiModelProperty(value = "系統級加密秘钥")
	private String secretKey;
	/**
	 * 数据加密秘钥
	 */
	@ApiModelProperty(value = "数据加密秘钥")
	private String dataKey;
	/**
	 * 域名
	 */
	@ApiModelProperty(value = "域名")
	private String domain;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@TableField(fill = FieldFill.INSERT)
	private LocalDateTime createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private LocalDateTime updateTime;

	/**
	 * 是否使用AES新的解密方式 0 不启用 1 启用
	 */
	private Integer aesNew;

}
