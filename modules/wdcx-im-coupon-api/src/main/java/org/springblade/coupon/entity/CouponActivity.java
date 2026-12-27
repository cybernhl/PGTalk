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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 優惠券活動实体类
 *
 * @author BladeX
 * @since 2022-02-16
 */
@Data
@TableName("im_coupon_activity")
@ApiModel(value = "CouponActivity对象", description = "優惠券活動")
public class CouponActivity implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	@TableId(value = " id", type = IdType.AUTO)
	private Long id;
	/**
	 * 模板ID
	 */
	@ApiModelProperty(value = "模板ID")
	private String templateId;
	/**
	 * 活動名
	 */
	@ApiModelProperty(value = "活動名")
	private String name;
	/**
	 * 優惠券名
	 */
	@ApiModelProperty(value = "優惠券名")
	private String couponName;
	/**
	 * 優惠券分類
	 */
	@ApiModelProperty(value = "優惠券分類 0 立減 1 滿減")
	private Integer couponCategory;
	/**
	 * 封面
	 */
	@ApiModelProperty(value = "封面")
	private String cover;
	/**
	 * 活動說明
	 */
	@ApiModelProperty(value = "活動說明")
	private String activityDesc;
	/**
	 * 開始時間
	 */
	@ApiModelProperty(value = "開始時間")
	private LocalDateTime beginTime;
	/**
	 * 結束時間
	 */
	@ApiModelProperty(value = "結束時間")
	private LocalDateTime endTime;
	/**
	 * 發放方式 0 後台贈送 1 通用 2 兌換 3 任務 4 購買
	 */
	@ApiModelProperty(value = "發放方式 0 後台贈送 1 通用 2 兌換 3 任務 4 購買")
	private Integer giveType;
	/**
	 * 發放規則
	 */
	@ApiModelProperty(value = "發放規則")
	private String giveRule;
	/**
	 * 是否不限數量 0 限制數量 1 不限數量
	 */
	@ApiModelProperty(value = "是否不限數量 0 限制數量 1 不限數量")
	private Integer unlimited;
	/**
	 * 發行量
	 */
	@ApiModelProperty(value = "發行量")
	private Integer amount;
	/**
	 * 庫存
	 */
	@ApiModelProperty(value = "庫存")
	private Integer stock;
	/**
	 * 券碼類型 0 系統生成 1 通用券碼
	 */
	@ApiModelProperty(value = "券碼類型 0 系統生成 1 通用券碼")
	private Integer codeType;
	/**
	 * 券碼
	 */
	@ApiModelProperty(value = "券碼")
	private String couponCode;
	/**
	 * 領取限制
	 */
	@ApiModelProperty(value = "領取限制")
	private Integer giveLimit;
	/**
	 * 狀態 0 待發佈 1 已發佈 2 關閉 3 已過期
	 */
	@ApiModelProperty(value = "狀態 0 待發佈 1 已發佈 2 關閉 3 已過期")
	private Integer status;
	/**
	 * 排序
	 */
	@ApiModelProperty(value = "排序")
	private Integer sort;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;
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


}
