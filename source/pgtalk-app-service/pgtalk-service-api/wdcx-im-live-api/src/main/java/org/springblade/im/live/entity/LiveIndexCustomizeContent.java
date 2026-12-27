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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 直播首頁自定義內容实体类
 *
 * @author BladeX
 * @since 2022-03-07
 */
@Data
@TableName("im_live_index_customize_content")
@ApiModel(value = "LiveIndexCustomizeContent对象", description = "直播首頁自定義內容")
public class LiveIndexCustomizeContent implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 主播ID
	 */
	@ApiModelProperty(value = "主播ID")
	private Long anchorId;
	/**
	 * 主播名
	 */
	@ApiModelProperty(value = "主播名")
	private String name;
	/**
	 * 頭像
	 */
	@ApiModelProperty(value = "頭像")
	private String avatar;
	/**
	 * 狀態 0 停用 1 開啟
	 */
	@ApiModelProperty(value = "狀態 0 停用 1 開啟")
	private Integer status;
	/**
	 * 模塊類型 1 正在熱播 2 熱門直播主
	 */
	@ApiModelProperty(value = "模塊類型 1 正在熱播 2 熱門直播主")
	private Integer modelType;
	/**
	 * 排序
	 */
	@ApiModelProperty(value = "排序")
	private Integer sort;
	/**
	 * 簽名
	 */
	@ApiModelProperty(value = "簽名")
	private String sign;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;
	/**
	 * 創建時間
	 */
	@ApiModelProperty(value = "創建時間")
	private LocalDateTime createTime;
	/**
	 * 修改時間
	 */
	@ApiModelProperty(value = "修改時間")
	private LocalDateTime updateTime;


}
