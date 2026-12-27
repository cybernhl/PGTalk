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
package org.springblade.coupon.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 用戶優惠券实体类
 *
 * @author BladeX
 * @since 2022-02-16
 */
@Data
@TableName("im_coupon")
@ApiModel(value = "Coupon对象", description = "用戶優惠券")
public class Coupon implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 優惠券ID
	 */
	@ApiModelProperty(value = "優惠券ID")
	private String id;
	/**
	 * 用戶ID
	 */
	@ApiModelProperty(value = "用戶ID")
	private Long userId;
	/**
	 * 活動ID
	 */
	@ApiModelProperty(value = "活動ID")
	private Long activityId;
	/**
	 * 優惠券模板ID
	 */
	@ApiModelProperty(value = "優惠券模板ID")
	private String templateId;
	/**
	 * 券名
	 */
	@ApiModelProperty(value = "券名")
	private String couponName;
	/**
	 * 可使用時間
	 */
	@ApiModelProperty(value = "可使用時間")
	private LocalDateTime beginTime;
	/**
	 * 過期時間
	 */
	@ApiModelProperty(value = "過期時間")
	private LocalDateTime expireTime;
	/**
	 * 優惠券分類
	 */
	@ApiModelProperty(value = "優惠券分類")
	private Integer couponCategory;
	/**
	 * 優惠券Logo
	 */
	@ApiModelProperty(value = "優惠券Logo")
	private String couponLogo;
	/**
	 * 優惠券規則
	 */
	@ApiModelProperty(value = "優惠券規則")
	private String couponRule;
	/**
	 * 券碼
	 */
	@ApiModelProperty(value = "券碼")
	private String couponCode;
	/**
	 * 狀態 0 未使用 1 已使用 2 已過期
	 */
	@ApiModelProperty(value = "狀態 0 未使用 1 已使用 2 已過期")
	private Integer status;
	/**
	 * 來源 0 後台贈送 1 主動領取 2 兌換 3 任務 4 購買
	 */
	@ApiModelProperty(value = "來源 0 後台贈送 1 主動領取 2 兌換 3 任務 4 購買")
	private Integer source;
	/**
	 * 關聯ID
	 */
	@ApiModelProperty(value = "關聯ID")
	private String associateId;
	/**
	 * 使用時間
	 */
	@ApiModelProperty(value = "使用時間")
	private LocalDateTime useTime;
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

	@ApiModelProperty(value = "最大優惠金額")
	@TableField(exist = false)
	private Integer maxDiscountMoney;

	@ApiModelProperty(value = "訂單類型")
	private Integer orderType;
}
