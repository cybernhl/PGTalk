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

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 宗教祈福配置实体类
 *
 * @author BladeX
 * @since 2022-01-06
 */
@Data
@TableName("im_religious_blessing_config")
@ApiModel(value = "ReligiousBlessingConfig对象", description = "宗教祈福配置")
public class ReligiousBlessingConfig implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@TableId(value = "id", type = IdType.AUTO)
	@ApiModelProperty(value = "主鍵")
	private Long id;
	/**
	 * 商家ID
	 */
	@ApiModelProperty(value = "商家ID")
	private Long businessId;
	/**
	 * 寺廟名
	 */
	@ApiModelProperty(value = "寺廟名")
	@TableField(condition = SqlCondition.LIKE)
	private String templeName;
	/**
	 * 燈名
	 */
	@ApiModelProperty(value = "燈名")
	private String lightName;
	/**
	 * 封面
	 */
	@ApiModelProperty(value = "封面")
	private String cover;
	/**
	 * 介紹
	 */
	@ApiModelProperty(value = "介紹")
	private String introduce;
	/**
	 * 協議
	 */
	@ApiModelProperty(value = "協議")
	private String protocol;
	/**
	 * 首頁banner圖
	 */
	@ApiModelProperty(value = "首頁banner圖")
	private String frontBanner;
	/**
	 * 首頁主圖
	 */
	@ApiModelProperty(value = "首頁主圖")
	private String frontMainImg;
	/**
	 * 首頁點燈圖
	 */
	@ApiModelProperty(value = "首頁點燈圖")
	private String frontLightUpImg;
	/**
	 * 點燈背景圖
	 */
	@ApiModelProperty(value = "點燈背景圖")
	private String lightUpBackGroundImg;
	/**
	 * 點燈完成圖
	 */
	@ApiModelProperty(value = "點燈完成圖")
	private String lightUpFinishImg;
	/**
	 * 處理中圖示
	 */
	@ApiModelProperty(value = "處理中圖示")
	private String processingImg;
	/**
	 * 價格
	 */
	@ApiModelProperty(value = "價格")
	private BigDecimal price;
	/**
	 * 提醒說明事項
	 */
	@ApiModelProperty(value = "提醒說明事項")
	private String reminderDesc;
	/**
	 * 狀態 0 禁用 1 啟用
	 */
	@ApiModelProperty(value = "狀態 0 禁用 1 啟用")
	private Integer status;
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
