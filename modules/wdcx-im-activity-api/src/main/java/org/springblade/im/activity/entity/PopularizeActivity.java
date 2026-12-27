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
package org.springblade.im.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 铁粉计划活动实体类
 *
 * @author BladeX
 * @since 2021-06-02
 */
@Data
@TableName("im_popularize_activity")
@ApiModel(value = "PopularizeActivity对象", description = "铁粉计划活动")
public class PopularizeActivity implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 广告位
	 */
	@ApiModelProperty(value = "广告位")
	private String banner;
	/**
	 * 奖励额度
	 */
	@ApiModelProperty(value = "奖励额度")
	private BigDecimal reward;
	/**
	 * 满额奖励条件
	 */
	@ApiModelProperty(value = "满额奖励条件")
	private Integer fullCondition;
	/**
	 * 介绍
	 */
	@ApiModelProperty(value = "介绍")
	private String introduction;
	/**
	 * 状态 0 停用 1 启用
	 */
	@ApiModelProperty(value = "状态 0 停用 1 启用")
	private Integer status;
	/**
	 * 外部banner
	 */
	@ApiModelProperty(value = "外部banner")
	private String outerBanner;
	/**
	 * 状态 0 停用 1 启用
	 */
	@ApiModelProperty(value = "状态 0 停用 1 启用")
	private Integer outerBannerStatus;
	/**
	 * 弹窗
	 */
	@ApiModelProperty(value = "弹窗")
	private String popUpsImage;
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

	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private String operator;

	/**
	 * 鐵粉群主Id
	 *
	 */
	@ApiModelProperty(value = "鐵粉群主Id")
	private Long popGroupLordId;

	/**
	 * 鐵粉群Id
	 *
	 */
	@ApiModelProperty(value = "鐵粉群Id")
	private Long popGroupId;

	/**
	 * 鐵粉群頭像
	 */
	@ApiModelProperty(value = "鐵粉群頭像")
	private String popHeadUrl;

	/**
	 * 鐵粉群群名字
	 */
	@ApiModelProperty(value = "鐵粉群群名字")
	private String popName;
}
