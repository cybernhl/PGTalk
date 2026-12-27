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
package org.springblade.im.movie.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 首頁影視模塊实体类
 *
 * @author BladeX
 * @since 2021-12-20
 */
@Data
@TableName("im_movie_index_module")
@ApiModel(value = "MovieIndexModule对象", description = "首頁影視模塊")
public class MovieIndexModule implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@TableId(value = "id", type = IdType.AUTO)
	@ApiModelProperty(value = "主鍵")
	private Long id;
	/**
	 * 標題
	 */
	@ApiModelProperty(value = "標題")
	private String title;
	/**
	 * 副標題
	 */
	@ApiModelProperty(value = "副標題")
	private String subTitle;
	/**
	 * 主圖
	 */
	@ApiModelProperty(value = "主圖")
	private String mainCover;
	/**
	 * 次圖
	 */
	@ApiModelProperty(value = "次圖")
	private String secondaryCover;
	/**
	 * 關聯ID
	 */
	@ApiModelProperty(value = "關聯ID")
	@TableField(condition = SqlCondition.EQUAL)
	private String associateId;
	/**
	 * 狀態 0 下架 1 上架
	 */
	@ApiModelProperty(value = "狀態 0 下架 1 上架")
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
