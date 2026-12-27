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
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 影片搜索記錄实体类
 *
 * @author BladeX
 * @since 2022-07-21
 */
@Data
@TableName("im_movie_search_record")
@ApiModel(value = "MovieSearchRecord对象", description = "影片搜索記錄")
public class MovieSearchRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用戶ID
	 */
	@ApiModelProperty(value = "用戶ID")
	private Long userId;
	/**
	 * 關鍵詞
	 */
	@ApiModelProperty(value = "關鍵詞")
	private String keyword;

	/**
	 * 創建時間
	 */
	@ApiModelProperty(value = "創建時間")
	private LocalDateTime createTime;

	/**
	 * 状态[0:未删除,1:删除]
	 */
	@TableLogic
	@ApiModelProperty(value = "是否已删除")
	private Integer isDeleted;

}
