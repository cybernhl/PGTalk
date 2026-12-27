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
package org.springblade.mongo.model.document;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 朋友圈实体类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Data
@Document("ImFeed")
@ApiModel(value = "Feed对象", description = "朋友圈")
public class FeedDoc implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	private String id;
	private Long belongUserId;
	private String feedText;
	private String feedImgs;
	private Long userId;
	private String userName;
	private String userHeadUrl;
	private Long createTime;
	private Integer status;
	private long feedId;
	private String lat;
	private String lng;
	private String address;
	private String at;
	private String uids;
	private String feedVideo;
	private int priv;
	private String ext;
	private Integer isOfficialStar;
	private String feedThumbnail;
	private Integer shareCount = 0;

	@DBRef
	private List<FeedPraiseDoc> imFeedPraises =new ArrayList<FeedPraiseDoc>();
	private List<FeedCommentDoc> imFeedComments=new ArrayList<FeedCommentDoc>();
	private List<FeedUserDoc> atUsers=new ArrayList<FeedUserDoc>();
}
