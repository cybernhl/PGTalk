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
 * 首頁快捷功能实体类
 *
 * @author BladeX
 * @since 2021-12-20
 */
@Data
@TableName("im_index_quick_features")
@ApiModel(value = "IndexQuickFeatures对象", description = "首頁快捷功能")
public class IndexQuickFeatures implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	@TableId(value = "id", type = IdType.AUTO)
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
	 * 安卓下載地址
	 */
	@ApiModelProperty(value = "安卓下載地址")
	private String androidDownloadUrl;
	/**
	 * 蘋果下載地址
	 */
	@ApiModelProperty(value = "蘋果下載地址")
	private String iosDownloadUrl;
	/**
	 * 是否開放 0 不開放 1 開放
	 */
	@ApiModelProperty(value = "是否開放 0 不開放 1 開放")
	private Integer open;
	/**
	 * 開放提示
	 */
	@ApiModelProperty(value = "開放提示")
	private String openRemind;
	/**
	 * 打開方式 0 内部 1 外部
	 */
	@ApiModelProperty(value = "打開方式 0 内部 1 外部")
	private Integer openType;
	/**
	 * 是否攜帶token 0 否 1 是
	 */
	@ApiModelProperty(value = "是否攜帶token 0 否 1 是")
	private Integer carryToken;
	/**
	 * 排序
	 */
	@ApiModelProperty(value = "排序")
	private Integer sort;
	/**
	 * 是否啟用 0 不啟用 1 啟用
	 */
	@ApiModelProperty(value = "是否啟用 0 不啟用 1 啟用")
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

	@ApiModelProperty(value = "前端是否跳轉提示 0 否 1 是")
	private Integer isShowJumpTips;

	@ApiModelProperty(value = "跳轉提示")
	private String jumpTips;

	@ApiModelProperty(value = "0 導航頁面  1 全部服務")
	private Integer displayLocation;

	@ApiModelProperty(value = "例：1 熱門服務  2 飲食服務 3 購物服務")
	private Integer allServicesId;
}
