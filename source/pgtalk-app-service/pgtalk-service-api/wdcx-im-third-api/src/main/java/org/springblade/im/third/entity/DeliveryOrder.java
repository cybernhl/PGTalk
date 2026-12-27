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
 * 外送订单实体类
 *
 * @author BladeX
 * @since 2021-09-17
 */
@Data
@TableName("im_delivery_order")
@ApiModel(value = "DeliveryOrder对象", description = "外送订单")
public class DeliveryOrder implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 平台订单号
	 */
	@ApiModelProperty(value = "平台订单号")
	private String platformOrderNo;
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
	 * 订单号
	 */
	@ApiModelProperty(value = "订单号")
	private String transactionId;
	/**
	 * 报价
	 */
	@ApiModelProperty(value = "报价")
	private BigDecimal quotation;
	/**
	 * 货币
	 */
	@ApiModelProperty(value = "货币")
	private String currency;
	/**
	 * 优先费用
	 */
	@ApiModelProperty(value = "优先费用")
	private BigDecimal tips;
	/**
	 * 平台服务费
	 */
	@ApiModelProperty(value = "平台服务费")
	private BigDecimal platformServiceCharge;
	/**
	 * 订单总费用
	 */
	@ApiModelProperty(value = "订单总费用")
	private BigDecimal orderTotal;
	/**
	 * 实付订单总金额
	 */
	@ApiModelProperty(value = "实付订单总金额")
	private BigDecimal paymentAmountTotal;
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
	 * 实付金额
	 */
	@ApiModelProperty(value = "实付金额")
	private BigDecimal paymentAmount;
	/**
	 * 商家实际到账金额
	 */
	@ApiModelProperty(value = "商家实际到账金额")
	private BigDecimal merchantRealMoney;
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
	 * 服务类型
	 */
	@ApiModelProperty(value = "服务类型")
	private String serviceType;
	/**
	 * 服务类型Id
	 */
	@ApiModelProperty(value = "服务类型Id")
	private Long serviceTypeId;
	/**
	 * 附加服务
	 */
	@ApiModelProperty(value = "附加服务")
	private String specialRequests;
	/**
	 * 联系人
	 */
	@ApiModelProperty(value = "联系人")
	private String contactName;
	/**
	 * 联系方式
	 */
	@ApiModelProperty(value = "联系方式")
	private String contactPhone;
	/**
	 * 地点
	 */
	@ApiModelProperty(value = "地点")
	private String address;
	/**
	 * 司机Id
	 */
	@ApiModelProperty(value = "司机Id")
	private String driverId;
	/**
	 * 司机信息
	 */
	@ApiModelProperty(value = "司机信息")
	private String driverInfo;
	/**
	 * 共享链接
	 */
	@ApiModelProperty(value = "共享链接")
	private String shareLink;
	/**
	 * 交货信息
	 */
	@ApiModelProperty(value = "交货信息")
	private String deliveries;
	/**
	 * 外送类型 0 即时订单 1 预约订单
	 */
	@ApiModelProperty(value = "外送类型 0 即时订单 1 预约订单")
	private Integer deliveryType;
	/**
	 * 预约时间
	 */
	@ApiModelProperty(value = "预约时间")
	private LocalDateTime scheduleTime;
	/**
	 * 订单状态
	 */
	@ApiModelProperty(value = "订单状态")
	private String orderStatus;
	/**
	 * 支付状态
	 */
	@ApiModelProperty(value = "支付状态")
	private Integer payStatus;
	/**
	 * 支付时间
	 */
	@ApiModelProperty(value = "支付时间")
	private LocalDateTime payTime;
	/**
	 * 订单完成时间
	 */
	@ApiModelProperty(value = "订单完成时间")
	private LocalDateTime completeTime;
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
	 * 上一个订单号
	 */
	@ApiModelProperty(value = "上一个订单号")
	private String prevTransactionId;

	/**
	 * 支付方式 0 PGP 1 信用卡
	 */
	@ApiModelProperty(value = "支付方式 0 PGP 1 信用卡")
	private Integer payType;

	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

	/**
	 * 订单状态描述
	 */
	@ApiModelProperty(value = "订单状态描述")
	private String orderStatusDesc;

	/**
	 * 前一個訂單狀態
	 */
	@ApiModelProperty(value = "前一個訂單狀態")
	private String prevOrderStatus;

	/**
	 * 市场
	 */
	@ApiModelProperty(value = "市场")
	private String market;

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
