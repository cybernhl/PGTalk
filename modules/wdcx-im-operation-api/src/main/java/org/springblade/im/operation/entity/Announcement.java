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
package org.springblade.im.operation.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * 公告管理实体类
 *
 * @author BladeX
 * @since 2020-04-12
 */
@Data
@TableName("im_announcement")
@ApiModel(value = "Announcement对象", description = "公告管理")
@Accessors(chain = true)
public class Announcement implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	private Long id;
	/**
	 * 标题
	 */
	@ApiModelProperty(value = "标题")
	private String title;
	/**
	 * 副标题
	 */
	@ApiModelProperty(value = "副标题")
	private String subTitle;
	/**
	 * 封面
	 */
	@ApiModelProperty(value = "封面")
	private String cover;
	/**
	 * 内容
	 */
	@ApiModelProperty(value = "内容")
	private String content;
	/**
	 * 类型 0 系统公告 1 商家公告 2 新闻公告
	 */
	@ApiModelProperty(value = "类型 0 系统公告 1 商家公告 2 新闻公告 3 熱門訊息 4 PGTalk官方 5 PGTV公告")
	private Integer type;
	/**
	 * 是否弹窗 0 否 1是
	 */
	@ApiModelProperty(value = "是否弹窗 0 否 1是")
	private Integer popUps;
	/**
	 * 是否外链 0 否1是
	 */
	@ApiModelProperty(value = "是否外链 0 否1是")
	private Integer isUrl;
	/**
	 * 发布状态 0 未发布 1发布
	 */
	@ApiModelProperty(value = "发布状态 0 未发布 1发布")
	private Integer publishFlag;
	/**
	 * 外链
	 */
	@ApiModelProperty(value = "外链")
	private String outerLink;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@TableField(fill = FieldFill.INSERT)
	private Date createTime;
	/**
	 * 发布时间
	 */
	@ApiModelProperty(value = "发布时间")
	private Date publishTime;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private Date updateTime;

	@ApiModelProperty("弹框图片")
	private String popImage;

	@ApiModelProperty("是否官方訊息")
	private Integer isOfficial;

	@ApiModelProperty("0： 即刻发送，1： 预约发送")
	private Integer sendType;

	@ApiModelProperty("预约发送时间")
	private Date sendTime;

	@ApiModelProperty("发送状态：0： 未发送，1： 已发送")
	private Integer status;

	/**
	 * 跳轉類型 0 內部 1 外部 2 商家 3 個人主頁 4 Life動態
	 */
	@ApiModelProperty(value = "跳轉類型 0 內部 1 外部 2 商家 3 個人主頁 4 Life動態 5 直播 6 PG影片")
	private Integer jumpType;

	/**
	 * 是否携带token 0 否 1 是
	 */
	@ApiModelProperty(value = "是否携带token 0 否 1 是")
	private Integer carryToken;
}
