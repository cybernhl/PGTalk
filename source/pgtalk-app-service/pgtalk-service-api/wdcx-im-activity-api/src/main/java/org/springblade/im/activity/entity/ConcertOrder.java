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
 * 演唱會訂單实体类
 *
 * @author BladeX
 * @since 2022-02-09
 */
@Data
@TableName("im_concert_order")
@ApiModel(value = "ConcertOrder对象", description = "演唱會訂單")
public class ConcertOrder implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 訂單號
	 */
	@ApiModelProperty(value = "訂單號")
	@TableId(type = IdType.INPUT)
	private String id;
	/**
	 * 用戶ID
	 */
	@ApiModelProperty(value = "用戶ID")
	private Long userId;
	/**
	 * 商家ID
	 */
	@ApiModelProperty(value = "商家ID")
	private Long businessId;
	/**
	 * 檢票用戶ID
	 */
	@ApiModelProperty(value = "檢票用戶ID")
	private Long wicketUserId;
	/**
	 * 活動ID
	 */
	@ApiModelProperty(value = "活動ID")
	private Long activityId;
	/**
	 * 演唱會類型 0 校園演唱會 1 大型演唱會
	 */
	@ApiModelProperty(value = "演唱會類型 0 校園演唱會 1 大型演唱會")
	private Integer concertType;
	/**
	 * 場次ID
	 */
	@ApiModelProperty(value = "場次ID")
	private Long scheduleId;
	/**
	 * 門票ID
	 */
	@ApiModelProperty(value = "門票ID")
	private Long ticketId;
	/**
	 * 門票類型 0 會員票 1 學生票 2 校外票
	 */
	@ApiModelProperty(value = "門票類型 0 會員票 1 學生票 2 校外票 3 大型演唱會門票 4 身心障礙優惠票 5 身心障礙陪同票")
	private Integer ticketType;
	/**
	 * 姓名
	 */
	@ApiModelProperty(value = "姓名")
	private String fullName;
	/**
	 * 身份號碼
	 */
	@ApiModelProperty(value = "身份號碼")
	private String idNumber;
	/**
	 * 手機號
	 */
	@ApiModelProperty(value = "手機號")
	private String phone;
	/**
	 * 郵箱
	 */
	@ApiModelProperty(value = "郵箱")
	private String mail;
	/**
	 * 證件正面照
	 */
	@ApiModelProperty("證件正面照")
	private String frontUrl;
	/**
	 * 證件背面照
	 */
	@ApiModelProperty("背面照")
	private String behindUrl;
	/**
	 * 售價
	 */
	@ApiModelProperty(value = "售價")
	private BigDecimal price;
	/**
	 * 陪同票價
	 */
	@ApiModelProperty(value = "陪同票價")
	private BigDecimal accompanyPrice;
	/**
	 * 訂單價格
	 */
	@ApiModelProperty(value = "訂單價格")
	private BigDecimal totalAmount;
	/**
	 * 是否購買陪同票 0 否 1 是
	 */
	@ApiModelProperty(value = "是否購買陪同票 0 否 1 是")
	private Integer accompany;
	/**
	 * 優惠金額
	 */
	@ApiModelProperty(value = "優惠金額")
	private BigDecimal discount;
	/**
	 * 用戶實際支付金額
	 */
	@ApiModelProperty(value = "用戶實際支付金額")
	private BigDecimal realMoney;
	/**
	 * 公司承担金额
	 */
	@ApiModelProperty(value = "公司承担金额")
	private BigDecimal companyBearMoney;
	/**
	 * 商家承担金额
	 */
	@ApiModelProperty(value = "商家承担金额")
	private BigDecimal merchantBearMoney;
	/**
	 * 商家实际到账金额
	 */
	@ApiModelProperty(value = "商家实际到账金额")
	private BigDecimal merchantRealMoney;
	/**
	 * 优惠折扣活动后用户给支付金额
	 */
	@ApiModelProperty(value = "优惠折扣活动后用户给支付金额")
	private BigDecimal userPayAfterDiscount;
	/**
	 * 商家优惠折扣活动后到账金额
	 */
	@ApiModelProperty(value = "商家优惠折扣活动后到账金额")
	private BigDecimal merchantMoneyAfterDiscount;
	/**
	 * PT抵扣商家承担金额
	 */
	@ApiModelProperty(value = "PT抵扣商家承担金额")
	private BigDecimal ptMerchantBearMoney;
	/**
	 * 用户PT折扣金额
	 */
	@ApiModelProperty(value = "用户PT折扣金额")
	private BigDecimal ptDiscountMoney;
	/**
	 * PT活动公司承担金额
	 */
	@ApiModelProperty(value = "PT活动公司承担金额")
	private BigDecimal ptCompanyBearMoney;
	/**
	 * 用户优惠券折扣金额
	 */
	@ApiModelProperty(value = "用户优惠券折扣金额")
	private BigDecimal couponDiscountMoney;
	/**
	 * 优惠折扣活动后用户给支付金额
	 */
	@ApiModelProperty(value = "用户优惠券折扣后用户给支付金额")
	private BigDecimal userPayAfterCouponDiscount;
	/**
	 * 商家优惠折扣活动后到账金额
	 */
	@ApiModelProperty(value = "商家优惠券折扣后到账金额")
	private BigDecimal merchantMoneyAfterCouponDiscount;
	/**
	 * 優惠券ID
	 */
	@ApiModelProperty(value = "優惠券ID")
	private String couponId;
	/**
	 * 支付類型 0 PGP 1 信用卡
	 */
	@ApiModelProperty(value = "支付類型 0 PGP 1 信用卡")
	private Integer payType;
	/**
	 * 審核狀態 0 審核中 1 審核成功 2 審核失敗
	 */
	@ApiModelProperty(value = "審核狀態 0 審核中 1 審核成功 2 審核失敗")
	private Integer auditStatus;
	/**
	 * 支付狀態 0 待支付 1 支付成功 2 支付失敗 3 支付取消 4 已退款
	 */
	@ApiModelProperty(value = "支付狀態 0 待支付 1 支付成功 2 支付失敗 3 支付取消 4 已退款")
	private Integer payStatus;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private String operator;
	/**
	 * 審核時間
	 */
	@ApiModelProperty(value = "審核時間")
	private LocalDateTime auditTime;
	/**
	 * 支付時間
	 */
	@ApiModelProperty(value = "支付時間")
	private LocalDateTime payTime;
	/**
	 * 門票狀態 0 待使用 1 已使用 2 已過期
	 */
	@ApiModelProperty(value = "門票狀態 0 待使用 1 已使用 2 已過期")
	private Integer ticketStatus;
	/**
	 * 使用時間
	 */
	@ApiModelProperty(value = "使用時間")
	private LocalDateTime usageTime;
	/**
	 * 創建時間
	 */
	@ApiModelProperty(value = "創建時間")
	private LocalDateTime createTime;
	/**
	 * 更新時間
	 */
	@ApiModelProperty(value = "更新時間")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private LocalDateTime updateTime;
	/**
	 * 審核備註
	 */
	@ApiModelProperty(value = "審核備註")
	private String auditRemark;
}
