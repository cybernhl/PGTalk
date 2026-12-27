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
package org.springblade.im.feed.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 朋友圈实体类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Data
@TableName("im_feed")
@ApiModel(value = "Feed对象", description = "朋友圈")
public class Feed implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	private String feedText;
	private String feedImgs;
	@ApiModelProperty(value = "朋友圈圖片縮略圖")
	private String feedThumbnail;
	/**
	 * 分享的短视频
	 */
	@ApiModelProperty(value = "分享的短视频")
	private String feedVideo;
	private Long userId;
	private String userName;
	private String userHeadUrl;
	private Long createTime;
	/**
	 * 1正常-1删除
	 */
	@ApiModelProperty(value = "1正常-1删除")
	private Integer status;
	private String lat;
	private String lng;
	private String address;
	/**
	 * 0 好友 1 私密 2 部分可见 3 部分不可见 4 公開
	 */
	@ApiModelProperty(value = "0 公开 1 私密 2 部分可见 3 部分不可见")
	private Integer priv;
	private String at;
	/**
	 * 限制部分的的用户id
	 */
	@ApiModelProperty(value = "限制部分的的用户id")
	private String uids;
	/**
	 * 扩展字段
	 */
	@ApiModelProperty(value = "扩展字段")
	private String ext;

	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;
	/**
	 * 修改时间
	 */
	@ApiModelProperty(value = "修改时间")
	private Long updateTime;

	@ApiModelProperty(value = "分享數量")
	private Integer shareCount;
}
