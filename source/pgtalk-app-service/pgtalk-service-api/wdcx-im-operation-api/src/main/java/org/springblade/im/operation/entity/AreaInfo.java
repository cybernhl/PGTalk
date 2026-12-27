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
 * 国家或区号信息实体类
 *
 * @author BladeX
 * @since 2020-03-18
 */
@Data
@TableName("buss_area_info")
@ApiModel(value = "AreaInfo对象", description = "国家或区号信息")
public class AreaInfo implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Integer id;
	/**
	 * 中文名称
	 */
	@ApiModelProperty(value = "中文名称")
	@TableField("chineseName")
	private String chineseName;
	/**
	 * 区号
	 */
	@ApiModelProperty(value = "区号")
	private String code;
	private String land;
	/**
	 * 国家或地区英文名
	 */
	@ApiModelProperty(value = "国家或地区英文名")
	@TableField("nationalName")
	private String nationalName;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@TableField("createTime")
	private LocalDateTime createTime;


}
