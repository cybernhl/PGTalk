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
 * 用户支付订单表实体类
 *
 * @author BladeX
 * @since 2020-09-01
 */
@Data
@TableName("im_user_pay_orders")
@ApiModel(value = "UserPayOrders对象", description = "用户支付订单表")
public class UserPayOrders implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	private String id;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;
	/**
	 * 商家id
	 */
	@ApiModelProperty(value = "商家id")
	private Long businessId;
	/**
	 * 应用id
	 */
	@ApiModelProperty(value = "应用id")
	private String mchId;
	/**
	 * 商品描述
	 */
	@ApiModelProperty(value = "商品描述")
	private String description;
	/**
	 * 商户订单号
	 */
	@ApiModelProperty(value = "商户订单号")
	private String outTradeNo;
	/**
	 * 平台支付订单号
	 */
	@ApiModelProperty(value = "平台支付订单号")
	private String transactionId;
	/**
	 * 金额
	 */
	@ApiModelProperty(value = "金额")
	private BigDecimal amount;
	/**
	 * 手续费
	 */
	@ApiModelProperty(value = "手续费")
	private BigDecimal payFee;
	/**
	 * 总金额
	 */
	@ApiModelProperty(value = "总金额")
	private BigDecimal total;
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
	 * 回调地址
	 */
	@ApiModelProperty(value = "回调地址")
	private String notifyUrl;
	/**
	 * 重定向地址
	 */
	@ApiModelProperty("重定向地址")
	private String redirectUrl;
	/**
	 * 交易状态
	 */
	@ApiModelProperty(value = "交易状态")
	private String tradeState;
	/**
	 * 交易状态描述
	 */
	@ApiModelProperty(value = "交易状态描述")
	private String tradeStateDesc;
	/**
	 * 交易结束时间
	 */
	@ApiModelProperty(value = "交易结束时间")
	private LocalDateTime expireTime;
	/**
	 * 附加数据
	 */
	@ApiModelProperty(value = "附加数据")
	private String attach;
	/**
	 * 回调状态 0 未回调 1 回调成功 2 回调失败
	 */
	@ApiModelProperty(value = "回调状态 0 未回调 1 回调成功 2 回调失败")
	private Integer callback;
	/**
	 * 回调时间
	 */
	@ApiModelProperty(value = "回调时间")
	private LocalDateTime callbackTime;
	/**
	 * 支付时间
	 */
	@ApiModelProperty(value = "支付时间")
	private LocalDateTime payTime;

	/**
	 * 交易類型
	 */
	@ApiModelProperty(value = "交易類型")
	private String tradeType;
	/**
	 * 支付方式 0 PGP 1 信用卡
	 */
	@ApiModelProperty(value = "支付方式 0 PGP 1 信用卡")
	private Integer payType;
	/**
	 * 用戶實際支付
	 */
	@ApiModelProperty(value = "用戶實際支付")
	private BigDecimal realMoney;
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
	 * 商家实际到账金额
	 */
	@ApiModelProperty(value = "商家实际到账金额")
	private BigDecimal merchantRealMoney;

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
	 * 付款碼
	 */
	@ApiModelProperty(value = "付款碼")
	private String paymentCode;
	/**
	 * 參與優惠金額
	 */
	@ApiModelProperty(value = "參與優惠金額")
	private BigDecimal useDiscountMoney;
}
