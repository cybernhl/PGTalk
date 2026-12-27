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
package org.springblade.im.third.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 外送小费实体类
 *
 * @author BladeX
 * @since 2021-09-23
 */
@Data
@TableName("im_delivery_tips")
@ApiModel(value = "DeliveryTips对象", description = "外送小费")
public class DeliveryTips implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主鍵")
	private String id;

	/**
	 * 用户ID
	 */
	@ApiModelProperty(value = "主鍵")
	private Long userId;
	/**
	 * 平台订单号
	 */
	@ApiModelProperty(value = "平台订单号")
	private String platformOrderNo;
	/**
	 * 外送平台订单号
	 */
	@ApiModelProperty(value = "外送平台订单号")
	private String transactionId;
	/**
	 * 实付优先费
	 */
	@ApiModelProperty(value = "实付优先费")
	private BigDecimal tips;
	/**
	 * 小计
	 */
	@ApiModelProperty(value = "小计")
	private BigDecimal subTotal;
	/**
	 * 优先费总额
	 */
	@ApiModelProperty(value = "优先费总额")
	private BigDecimal tipsTotal;
	/**
	 * 折扣金额
	 */
	@ApiModelProperty(value = "折扣金额")
	private BigDecimal discount;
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
	 * 实付金额
	 */
	@ApiModelProperty(value = "实付金额")
	private BigDecimal paymentAmount;
	/**
	 *
	 */
	@ApiModelProperty(value = "优惠折扣活动后用户给支付金额")
	private BigDecimal userPayAfterDiscount;
	/**
	 * 优惠折扣活动后商家到账金额
	 */
	@ApiModelProperty(value = "优惠折扣活动后商家到账金额")
	private BigDecimal merchantMoneyAfterDiscount;
	/**
	 * PT折扣金额
	 */
	@ApiModelProperty(value = "PT折扣金额")
	private BigDecimal ptDiscountMoney;
	/**
	 * PT活动公司承担金额
	 */
	@ApiModelProperty(value = "PT活动公司承担金额")
	private BigDecimal ptCompanyBearMoney;
	/**
	 * PT活动商家承担金额
	 */
	@ApiModelProperty(value = "PT活动商家承担金额")
	private BigDecimal ptMerchantBearMoney;
	/**
	 * 支付方式 0 PGP 1 信用卡
	 */
	@ApiModelProperty(value = "支付方式 0 PGP 1 信用卡")
	private Integer payType;
	/**
	 * 支付状态 0 待支付 1 成功 2 失败 3 取消
	 */
	@ApiModelProperty(value = "支付状态 0 待支付 1 成功 2 失败 3 取消")
	private Integer payStatus;
	/**
	 * 关联id
	 */
	@ApiModelProperty(value = "关联id")
	private String associateId;
	/**
	 * 支付时间
	 */
	@ApiModelProperty(value = "支付时间")
	private LocalDateTime payTime;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private LocalDateTime createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	private LocalDateTime updateTime;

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

}
