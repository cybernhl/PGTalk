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
import java.util.Date;

/**
 * 活动实体类
 *
 * @author BladeX
 * @since 2020-04-27
 */
@Data
@TableName("im_activity")
@ApiModel(value = "Activity对象", description = "活动")
public class Activity implements Serializable {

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
	 * 图标
	 */
	@ApiModelProperty(value = "图标")
	private String logo;
	/**
	 * 抽奖限制
	 */
	@ApiModelProperty(value = "抽奖限制")
	private BigDecimal lotteryLimit;
	/**
	 * 开始时间
	 */
	@ApiModelProperty(value = "开始时间")
	private Date startTime;
	/**
	 * 结束时间
	 */
	@ApiModelProperty(value = "结束时间")
	private Date endTime;
	/**
	 * 抽奖次数
	 */
	@ApiModelProperty(value = "抽奖次数")
	private Integer count;
	/**
	 * 是否启用购买抽奖次数
	 */
	@ApiModelProperty(value = "是否启用购买抽奖次数")
	private Integer enableBuyCount;
	/**
	 * 购买次数
	 */
	@ApiModelProperty(value = "购买次数")
	private Integer buyCount;
	/**
	 * 价格
	 */
	@ApiModelProperty(value = "价格")
	private BigDecimal price;
	/**
	 * 狀態 0 不啟用 1 啟用
	 */
	@ApiModelProperty(value = "狀態 0 不啟用 1 啟用")
	private Integer status;
	/**
	 * 紅包金額上限
	 */
	@ApiModelProperty(value = "紅包金額上限")
	private Integer moneyLimit;
	/**
	 * 创建时间
	 */
	@TableField(fill = FieldFill.INSERT)
	@ApiModelProperty(value = "创建时间")
	private Date createTime;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private String operator;
	/**
	 * 修改时间
	 */
	@TableField(fill = FieldFill.INSERT_UPDATE)
	@ApiModelProperty(value = "修改时间")
	private Date updateTime;

	/**
	 * 活动类型 0 转盘活动 1 红包活动
	 */
	@ApiModelProperty(value = "活动类型 0 转盘活动 1 红包活动")
	private Integer activityType;

	/**
	 * 是否顯示詳情 0 否 1 是
	 */
	@ApiModelProperty(value = "是否顯示詳情 0 否 1 是")
	private Integer isShowDetail;

	/**
	 * 詳情內容
	 */
	@ApiModelProperty(value = "詳情內容")
	private String detail;

}
