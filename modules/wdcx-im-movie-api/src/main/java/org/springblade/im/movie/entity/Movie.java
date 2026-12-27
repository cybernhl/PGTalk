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
 * 影片实体类
 *
 * @author BladeX
 * @since 2021-10-21
 */
@Data
@TableName("im_movie")
@ApiModel(value = "Movie对象", description = "影片")
public class Movie implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 影片名稱
	 */
	@ApiModelProperty(value = "影片名稱")
	private String movieName;
	/**
	 * 影片封面
	 */
	@ApiModelProperty(value = "影片封面")
	private String movieCover;
	/**
	 * 影片主打封面
	 */
	@ApiModelProperty(value = "影片主打封面")
	private String movieGoodCover;
	/**
	 * 劇集數
	 */
	@ApiModelProperty(value = "劇集數")
	private Integer setSize;
	/**
	 * 劇集數
	 */
	@ApiModelProperty(value = "时长(单位：秒)")
	private Integer duration;
	/**
	 * 是否付费
	 */
	@ApiModelProperty(value = "是否付费")
	private Integer isPay;
	/**
	 * 影片介紹
	 */
	@ApiModelProperty(value = "影片介紹")
	private String movieIntroduce;
	/**
     * 狀態 0 下架 1 上架
	 */
	@ApiModelProperty(value = "狀態 0 下架 1 上架")
	private Integer status;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@TableField(fill = FieldFill.INSERT)
	private LocalDateTime createTime;
	/**
	 * 修改时间
	 */
	@ApiModelProperty(value = "修改时间")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private LocalDateTime updateTime;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private String operator;
	/**
	 * 影片類型(二級分類)
	 */
	@ApiModelProperty(value = "影片類型(二級分類)", example = "1,2,5")
	private String movieType;
	/**
	 * 影片分類(一級分類)
	 */
	@ApiModelProperty(value = "影片分類(一級分類)", example = "1")
	private String movieCategory;
	/**
	 * 分類 0 電影 1 課程
	 */
	@ApiModelProperty(value = "分類 0 電影 1 課程")
	private Integer category;
	/**
	 * 是否主打推薦 0 否 1 是
	 */
	@ApiModelProperty(value = "是否主打推薦 0 否 1 是")
	private Integer isGood;
	/**
	 * 是否熱門 0 否 1 是
	 */
	@ApiModelProperty(value = "是否熱門 0 否 1 是")
	private Integer isHot;
	/**
	 * 是否最新 0 否 1 是
	 */
	@ApiModelProperty(value = "是否最新 0 否 1 是")
	private Integer isNew;
	/**
	 * 是否優惠 0 否 1 是
	 */
	@ApiModelProperty(value = "是否優惠 0 否 1 是")
	private Integer isDiscount;
	/**
	 * 簡介
	 */
	@ApiModelProperty(value = "影片簡介")
	private String movieDesc;
	/**
	 * 排序
	 */
	@ApiModelProperty(value = "排序")
	private Integer sort;

	/**
	 * 貨幣類型 0 PGP 1 鑽石
	 */
	@ApiModelProperty(value = "貨幣類型 0 PGP 1 鑽石")
	private Integer currencyType;
}
