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
package org.springblade.im.live.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 直播活動广告实体类
 *
 * @author BladeX
 * @since 2022-12-16
 */
@Data
@TableName("im_live_activity_advert")
@ApiModel(value = "LiveActivityAdvert对象", description = "直播活動广告")
public class LiveActivityAdvert implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 标题
	 */
	@ApiModelProperty(value = "标题")
	private String title;
	/**
	 * 封面
	 */
	@ApiModelProperty(value = "封面")
	private String cover;
	/**
	 * 活動类型
	 */
	@ApiModelProperty(value = "活動类型")
	private String activityType;
	/**
	 * 跳轉类型 0 直播活動 1 外鏈
	 */
	@ApiModelProperty(value = "跳轉类型 0 直播活動 1 外鏈")
	private Integer jumpType;
	/**
	 * 外链
	 */
	@ApiModelProperty(value = "外链")
	private String outerLink;
	/**
	 * 狀態 0 下架 1 上架
	 */
	@ApiModelProperty(value = "狀態 0 下架 1 上架")
	private Integer status;
	/**
	 * 是否携带token 0 否 1 是
	 */
	@ApiModelProperty(value = "是否携带token 0 否 1 是")
	private Integer carryToken;
	/**
	 * 排序
	 */
	@ApiModelProperty(value = "排序")
	private Integer sort;
	/**
	 * 活動開始時間
	 */
	@ApiModelProperty(value = "活動開始時間")
	private LocalDateTime startTime;
	/**
	 * 活動結束時間
	 */
	@ApiModelProperty(value = "活動結束時間")
	private LocalDateTime endTime;
	/**
	 * 下架時間
	 */
	@ApiModelProperty(value = "下架時間")
	private LocalDateTime takeDownTime;
	/**
	 * 上架時間
	 */
	@ApiModelProperty(value = "上架時間")
	private LocalDateTime launchTime;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private String operator;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@TableField(fill = FieldFill.INSERT)
	private LocalDateTime createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private LocalDateTime updateTime;


}
