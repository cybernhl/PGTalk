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
import org.springblade.im.feed.entity.FeedPraise;
import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.annotations.ApiModel;
import org.springframework.data.annotation.Id;

/**
 * 朋友圈点赞视图实体类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "FeedPraiseVO对象", description = "朋友圈点赞")
public class FeedPraiseVO extends FeedPraise {
	private static final long serialVersionUID = 1L;

	@Id
	private Long id;

	@ApiModelProperty(value = "用戶名")
	private String userName;

	@ApiModelProperty(value = "用戶頭像")
	private String userHeadUrl;

	@ApiModelProperty(value = "用戶ID")
	private Long userId;

	@ApiModelProperty(value = "朋友圈ID")
	private Long feedId;

	@ApiModelProperty(value = "創建時間")
	private Long createTime;

	private Long praiseTotal;

	//0 點贊 1 未點贊
	private Integer isPraise;

}
