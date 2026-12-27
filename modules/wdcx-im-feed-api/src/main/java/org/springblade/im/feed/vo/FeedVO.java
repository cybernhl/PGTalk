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
package org.springblade.im.feed.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.annotations.ApiModel;
import org.springblade.im.feed.entity.Feed;

/**
 * 朋友圈视图实体类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "FeedVO对象", description = "朋友圈")
public class FeedVO extends Feed {
	private static final long serialVersionUID = 1L;

	private Long id;

	private String feedText;

	/**
	 * 圖片
	 */
	@ApiModelProperty(value = "朋友圈圖片")
	private String feedImgs;

	/**
	 * 朋友圈縮略圖
	 */
	@ApiModelProperty(value = "朋友圈圖片縮略圖")
	private String feedThumbnail;

	/**
	 * 分享的短视频
	 */
	@ApiModelProperty(value = "分享的短视频")
	private String feedVideo;
	/**
	 * 點贊總數
	 */
	@ApiModelProperty(value = "點贊總數")
	private Integer praiseTotal;

	/**
	 * 閲覽數
	 */
	@ApiModelProperty(value = "閲覽數")
	private Integer lifeViewsTotal;

	/**
	 * 貼文係數
	 * （閲覽數+點贊數） *0.5
	 */
	@ApiModelProperty(value = "貼文係數")
	private Integer lifePostFactor;
}
