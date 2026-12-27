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
 * 直播內容配置实体类
 *
 * @author BladeX
 * @since 2022-03-07
 */
@Data
@TableName("im_live_model")
@ApiModel(value = "LiveModel对象", description = "直播內容配置")
public class LiveModel implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 模塊類型 2 正在熱播 3 熱門直播主
	 */
	@ApiModelProperty(value = "模塊類型 2 正在熱播 3 熱門直播主")
	private Integer modelType;
	/**
	 * 內容排序 0 自定義 1 鑽石 2 成就值
	 */
	@ApiModelProperty(value = "內容排序 0 自定義 1 鑽石 2 成就值")
	private Integer contentSorting;
	/**
	 * 查詢類型 1 日 2 周 3 月
	 */
	@ApiModelProperty(value = "查詢類型 1 日 2 周 3 月")
	private Integer searchType;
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
	 * 更新時間
	 */
	@ApiModelProperty(value = "更新時間")
	private LocalDateTime updateTime;


}
