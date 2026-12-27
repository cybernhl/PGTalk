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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 演唱會退票規則实体类
 *
 * @author BladeX
 * @since 2022-03-23
 */
@Data
@TableName("im_concert_refund_rule")
@ApiModel(value = "ConcertRefundRule对象", description = "演唱會退票規則")
public class ConcertRefundRule implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 活動ID
	 */
	@ApiModelProperty(value = "活動ID")
	private Long activityId;
	/**
	 * 開始（天）
	 */
	@ApiModelProperty(value = "開始（天）")
	private Integer beginDay;
	/**
	 * 結束（天）
	 */
	@ApiModelProperty(value = "結束（天）")
	private Integer endDay;
	/**
	 * 是否可退票
	 */
	@ApiModelProperty(value = "是否可退票 0 否 1 是")
	private Integer ifRefund;
	/**
	 * 手續費類型 0 固定 1 按比例
	 */
	@ApiModelProperty(value = "手續費類型 0 固定 1 按比例")
	private Integer feeType;
	/**
	 * 手續費
	 */
	@ApiModelProperty(value = "手續費")
	private BigDecimal handlingFee;
	/**
	 * 創建時間
	 */
	@ApiModelProperty(value = "創建時間")
	private LocalDateTime createTime;
	/**
	 * 更新時間
	 */
	@ApiModelProperty(value = "更新時間")
	private LocalDateTime updateTime;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;
	/**
	 * 狀態 0 刪除 1 正常
	 */
	@ApiModelProperty(value = "狀態 0 正常 1 刪除")
	private Integer isDeleted;

}
