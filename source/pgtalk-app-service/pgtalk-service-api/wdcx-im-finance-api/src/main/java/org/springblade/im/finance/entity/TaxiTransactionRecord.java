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
package org.springblade.im.finance.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 的士交易记录实体类
 *
 * @author BladeX
 * @since 2021-02-02
 */
@Data
@TableName("im_taxi_transaction_record")
@ApiModel(value = "TaxiTransactionRecord对象", description = "的士交易记录")
public class TaxiTransactionRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	private String id;
	/**
	 * 用户Id
	 */
	@ApiModelProperty(value = "用户Id")
	private Long userId;
	/**
	 * 商家id
	 */
	@ApiModelProperty(value = "商家id")
	private Long businessId;
	/**
	 * 商户id
	 */
	@ApiModelProperty(value = "商户id")
	private String mchId;
	/**
	 * 企业识别码
	 */
	@ApiModelProperty(value = "企业识别码")
	private String companyId;
	/**
	 * 订单号
	 */
	@ApiModelProperty(value = "订单号")
	private String orderNo;
	/**
	 * 流水号
	 */
	@ApiModelProperty(value = "流水号")
	private String transactionId;
	/**
	 * 交易金额
	 */
	@ApiModelProperty(value = "交易金额")
	private BigDecimal payment;
	/**
	 * 优惠金额
	 */
	@ApiModelProperty(value = "优惠金额")
	private BigDecimal discount;
	/**
	 * 金额
	 */
	@ApiModelProperty(value = "实际支付金额")
	private BigDecimal realMoney;
	/**
	 * 任务编号
	 */
	@ApiModelProperty(value = "任务编号")
	private String mission;
	/**
	 * 队员编号
	 */
	@ApiModelProperty(value = "队员编号")
	private String teamNumber;
	/**
	 * 支付状态
	 */
	@ApiModelProperty(value = "支付状态")
	private Integer payStatus;
	/**
	 * 支付时间
	 */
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
	 * 回调状态 0 待回调 1 回调成功 2 回调失败
	 */
	@ApiModelProperty(value = "回调状态 0 待回调 1 回调成功 2 回调失败")
	private Integer callbackStatus;
	/**
	 * 回调时间
	 */
	@ApiModelProperty(value = "回调时间")
	private LocalDateTime callbackTime;

	/**
	 * 司机名称
	 */
	@ApiModelProperty(value = "司机名称")
	private String driverName;

	/**
	 * 车牌号码
	 */
	@ApiModelProperty(value = "车牌号码")
	private String plateNumber;

	/**
	 * 支付方式 0 PGP 1 信用卡
	 */
	private Integer payType;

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
	 * PT活动商家承担金额
	 */
	@ApiModelProperty(value = "PT活动商家承担金额")
	private BigDecimal ptMerchantBearMoney;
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

}
