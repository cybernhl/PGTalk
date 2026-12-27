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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 電影分类表实体类
 *
 * @author BladeX
 * @since 2022-03-08
 */
@Data
@TableName("im_movie_category")
@ApiModel(value = "MovieCategory对象", description = "電影分类表")
public class MovieCategory implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 分類表ID
	 */
	@ApiModelProperty(value = "分類表ID")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 父ID
	 */
	@ApiModelProperty(value = "父ID")
	private Long pid;
	/**
	 * 分類類型 0 電影 1 課程
	 */
	@ApiModelProperty(value = "分類類型 0 電影 1 課程")
	private Integer type;
	/**
	 * 分類名稱
	 */
	@ApiModelProperty(value = "分類名稱")
	private String cateName;
	/**
	 * 排序
	 */
	@ApiModelProperty(value = "排序")
	private Integer sort;
	/**
	 * 圖標
	 */
	@ApiModelProperty(value = "圖標")
	private String pic;
	/**
	 * 是否顯示 0 不顯示 1 顯示
	 */
	@ApiModelProperty(value = "是否顯示 0 不顯示 1 顯示")
	private Boolean isShow;
	/**
	 * 添加时间
	 */
	@ApiModelProperty(value = "添加时间")
	private LocalDateTime createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	private LocalDateTime updateTime;
	/**
	 * 是否删除 0 否 1 是
	 */
	@ApiModelProperty(value = "是否删除 0 否 1 是")
	private Integer isDelete;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;


}
