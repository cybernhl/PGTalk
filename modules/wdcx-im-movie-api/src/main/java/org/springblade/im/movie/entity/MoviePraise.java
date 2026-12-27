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
 * 影片点赞实体类
 *
 * @author BladeX
 * @since 2022-10-27
 */
@Data
@TableName("im_movie_praise")
@ApiModel(value = "MoviePraise对象", description = "影片点赞")
public class MoviePraise implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 影片ID
	 */
	@ApiModelProperty(value = "影片ID")
	private Long movieId;
	/**
	 * 影片選集ID
	 */
	@ApiModelProperty(value = "影片選集ID")
	private Long movieSetId;
	/**
	 * 評論ID
	 */
	@ApiModelProperty(value = "評論ID")
	private Long commentId;
	/**
	 * 用戶ID
	 */
	@ApiModelProperty(value = "用戶ID")
	private Long userId;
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
	/**
	 * 点赞类型 0 点赞影片 1 点赞评论
	 */
	@ApiModelProperty(value = "点赞类型 0 点赞影片 1 点赞评论")
	private Integer praiseType;
	/**
	 * 状态 0 取消点赞 1 点赞
	 */
	@ApiModelProperty(value = "状态 0 取消 1 点赞")
	private Integer status;

}
