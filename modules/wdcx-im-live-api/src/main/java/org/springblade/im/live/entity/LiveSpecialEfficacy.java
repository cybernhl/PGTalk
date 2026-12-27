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
package org.springblade.im.live.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 直播特效实体类
 *
 * @author BladeX
 * @since 2022-01-19
 */
@Data
@TableName("im_live_special_efficacy")
@ApiModel(value = "LiveSpecialEfficacy对象", description = "直播特效")
public class LiveSpecialEfficacy implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 特效名稱
	 */
	@ApiModelProperty(value = "特效名稱")
	private String specialEfficacyName;
	/**
	 * 縮略圖
	 */
	@ApiModelProperty(value = "縮略圖")
	private String imageUrl;
	/**
	 * 特效類型 0 換臉 1 換背景
	 */
	@ApiModelProperty(value = "特效類型 0 換臉 1 換背景")
	private Integer specialEfficacyType;
	/**
	 * 特效url
	 */
	@ApiModelProperty(value = "特效url")
	private String specialEfficacyUrl;
	/**
	 * 狀態 0：禁用  1：启用
	 */
	@ApiModelProperty(value = "狀態 0：禁用  1：启用")
	private Integer status;
	/**
	 * 排序
	 */
	@ApiModelProperty(value = "排序")
	private Integer sort;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private String operator;
	/**
	 * 創建時間
	 */
	@ApiModelProperty(value = "創建時間")
	@TableField(fill = FieldFill.INSERT)
	private LocalDateTime createTime;
	/**
	 * 更新時間
	 */
	@ApiModelProperty(value = "更新時間")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private LocalDateTime updateTime;


}
