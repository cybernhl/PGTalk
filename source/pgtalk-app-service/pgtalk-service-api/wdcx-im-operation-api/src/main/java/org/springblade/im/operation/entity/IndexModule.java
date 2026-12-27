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

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.SqlCondition;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 首頁模塊配置实体类
 *
 * @author BladeX
 * @since 2021-12-20
 */
@Data
@TableName("im_index_module")
@ApiModel(value = "IndexModule对象", description = "首頁模塊配置")
public class IndexModule implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	private Long id;
	/**
	 * 標題
	 */
	@ApiModelProperty(value = "標題")
	@TableField(condition = SqlCondition.LIKE)
	private String title;
	/**
	 * 圖標
	 */
	@ApiModelProperty(value = "圖標")
	private String icon;
	/**
	 * 應用類型 0 原生app 1 h5 2 外部app
	 */
	@ApiModelProperty(value = "應用類型 0 原生app 1 h5 2 外部app")
	private Integer applicationType;
	/**
	 * 安卓地址
	 */
	@ApiModelProperty(value = "安卓地址")
	private String androidUrl;
	/**
	 * 蘋果地址
	 */
	@ApiModelProperty(value = "蘋果地址")
	private String iosUrl;
	/**
	 * 模塊類型 1 电影 2 正在熱播 3 熱門直播主 4 課程  5 外部應用 6 推薦影音 7 Life即時動態 8 banner位
	 */
	@ApiModelProperty(value = "模塊類型 1 电影 2 正在熱播 3 熱門直播主 4 課程  5 外部應用 6 推薦影音 7 Life即時動態 8 banner位 9 綫下商家 10 綫上商家")
	private Integer moduleType;

	/**
	 * json 扩展字段（影片類目ID)
	 */
	@ApiModelProperty(value = "json 扩展字段（影片類目ID)")
	private String extendData;

	/**
	 * 首頁類型
	 */
	@ApiModelProperty(value = "首頁類型 0 App首頁 1 直播首頁")
	private Integer indexType;
	/**
	 * 排序
	 */
	@ApiModelProperty(value = "排序")
	private Integer sort;
	/**
	 * 狀態 0 不啟用 1 啟用
	 */
	@ApiModelProperty(value = "狀態 0 不啟用 1 啟用")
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
