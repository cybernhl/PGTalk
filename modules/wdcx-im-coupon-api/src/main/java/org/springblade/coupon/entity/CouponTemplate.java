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

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 優惠券模板实体类
 *
 * @author BladeX
 * @since 2022-02-16
 */
@Data
@TableName(value = "im_coupon_template", autoResultMap = true)
@ApiModel(value = "CouponTemplate对象", description = "優惠券模板")
public class CouponTemplate implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 模板ID
	 */
	@ApiModelProperty(value = "模板ID")
	private String id;
	/**
	 * 券名
	 */
	@ApiModelProperty(value = "券名")
	private String name;
	/**
	 * logo
	 */
	@ApiModelProperty(value = "logo")
	private String logo;
	/**
	 * 使用說明
	 */
	@ApiModelProperty(value = "使用說明")
	private String useDesc;
	/**
	 * 注意事項
	 */
	@ApiModelProperty(value = "注意事項")
	private String attentionDesc;
	/**
	 * 優惠券分類 0 立減 1 滿減
	 */
	@ApiModelProperty(value = "優惠券分類 0 立減 1 滿減")
	private Integer category;
	/**
	 * 優惠券折扣規則
	 */
	@ApiModelProperty(value = "優惠券折扣規則", example = "base:基准,需要满多少才可以用 amount:额度,满减(20), 折扣(85), 立减(10) 格式：{ \"amount\": 1, \"base\": 10 }")
	private String discountRule;
	/**
	 * 有效期類型 1 固定日期 2 領取日開始計算
	 */
	@ApiModelProperty(value = "有效期類型 1 固定日期 2 領取日開始計算")
	private Integer periodType;
	/**
	 * 有效期規則
	 */
	@ApiModelProperty(value = "有效期規則", example = "{\"period\": 0, \"beginTime\": \"2022-02-14 09:42:27\", \"expiredTime\": \"2022-02-14 09:42:27\"}")
	private String expiration;
	/**
	 * 使用限制 0 通用 1 店家
	 */
	@ApiModelProperty(value = "使用限制 0 通用 1 店家")
	private Integer useLimit;
	/**
	 * 限制規則
	 */
	@ApiModelProperty(value = "限制規則")
	private String useRule;
	/**
	 * 優惠互斥 0 不與其他優惠共用 1 與商家優惠共用
	 */
	@ApiModelProperty(value = "優惠互斥 0 不與其他優惠共用 1 與商家優惠共用 ")
	private Integer discountExclusion;
	/**
	 * 狀態 0 待發佈 1 已發佈 2 已停用
	 */
	@ApiModelProperty(value = "狀態 0 待發佈 1 已發佈 2 已停用")
	private Integer status;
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
