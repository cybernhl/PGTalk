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
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 实体类
 *
 * @author BladeX
 * @since 2021-10-21
 */
@Data
@TableName("im_movie_set")
@ApiModel(value = "MovieSet对象", description = "影片选集")
public class MovieSet implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 影片Id
	 */
	@ApiModelProperty(value = "影片Id")
	private Long movieId;
	/**
	 * 集數
	 */
	@ApiModelProperty(value = "集數")
	private Integer episodeNumber;
	/**
	 * 選集標題
	 */
	@ApiModelProperty(value = "選集標題")
	private String movieSetTitle;
	/**
	 * 選集封面
	 */
	@ApiModelProperty(value = "選集封面")
	private String movieSetCover;
	/**
	 * 时长（单位：秒）
	 */
	@ApiModelProperty(value = "时长（单位：秒）")
	private Integer duration;
	/**
	 * 價格設定
	 */
	@ApiModelProperty(value = "價格設定")
	private BigDecimal movieSetPrice;
	/**
	 * 影片來源 0 上傳影片 1 youtube
	 */
	@ApiModelProperty(value = "影片來源 0 上傳影片 1 youtube")
	private Integer movieSource;
	/**
	 * 選集影片
	 */
	@ApiModelProperty(value = "選集影片")
	private String movieSetUrl;
	/**
	 * 選集影片源地址
	 */
	@ApiModelProperty(value = "選集影片源地址")
	private String movieSetSourceUrl;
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
	 * 狀態 0 刪除 1 正常
	 */
	@ApiModelProperty(value = "狀態 0 正常 1 刪除")
	private Integer isDeleted;
	/**
	 * 點讚數量
	 */
	@ApiModelProperty(value = "點讚數量")
	private Integer praiseNum;
	/**
	 * 評論數量
	 */
	@ApiModelProperty(value = "評論數量")
	private Integer commentNum;
	/**
	 * 分享數量
	 */
	@ApiModelProperty(value = "分享數量")
	private Integer shareNum;
}
