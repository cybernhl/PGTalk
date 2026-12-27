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
 * 影片評論表实体类
 *
 * @author BladeX
 * @since 2022-10-27
 */
@Data
@TableName("im_movie_comment")
@ApiModel(value = "MovieComment对象", description = "影片評論表")
public class MovieComment implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 評論ID
	 */
	@ApiModelProperty(value = "評論ID")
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
	 * 父評論ID
	 */
	@ApiModelProperty(value = "父評論ID")
	private Long rootCommentId;
	/**
	 * 評論用戶
	 */
	@ApiModelProperty(value = "評論用戶")
	private Long userId;
	/**
	 * 評論人名
	 */
	@ApiModelProperty(value = "評論人名")
	private String userName;
	/**
	 * 評論人頭像
	 */
	@ApiModelProperty(value = "評論人頭像")
	private String userHeadUrl;
	/**
	 * 評論內容
	 */
	@ApiModelProperty(value = "評論內容")
	private String content;
	/**
	 * 回復用戶ID
	 */
	@ApiModelProperty(value = "回復用戶ID")
	private Long replyUserId;
	/**
	 * 回復人名
	 */
	@ApiModelProperty(value = "回復人名")
	private String replyUserName;
	/**
	 * 回復人頭像
	 */
	@ApiModelProperty(value = "回復人頭像")
	private String replyUserHeadUrl;
	/**
	 * 點讚數量
	 */
	@ApiModelProperty(value = "點讚數量")
	private Integer praiseNum;
	/**
	 * 回復數量
	 */
	@ApiModelProperty(value = "回復數量")
	private Integer replyNum;
	/**
	 * 評論時間
	 */
	@ApiModelProperty(value = "評論時間")
	private LocalDateTime createTime;
	/**
	 * 状态[0:未删除,1:删除]
	 */
	@TableLogic
	@ApiModelProperty(value = "是否已删除")
	private Integer isDeleted;

}
