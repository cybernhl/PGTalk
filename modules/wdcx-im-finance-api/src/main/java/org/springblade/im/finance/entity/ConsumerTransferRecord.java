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
 * 消费转账记录实体类
 *
 * @author BladeX
 * @since 2021-03-22
 */
@Data
@TableName("im_consumer_transfer_record")
@ApiModel(value = "ConsumerTransferRecord对象", description = "消费转账记录")
public class ConsumerTransferRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用户ID
	 */
	@ApiModelProperty(value = "用户ID")
	private Long userId;
	/**
	 * 对方ID
	 */
	@ApiModelProperty(value = "对方ID")
	private Long destId;
	/**
	 * 付款金额
	 */
	@ApiModelProperty(value = "付款金额")
	private BigDecimal amount;
	/**
	 * 折扣金额
	 */
	@ApiModelProperty(value = "折扣金额")
	private BigDecimal discount;
	/**
	 * 实际金额
	 */
	@ApiModelProperty(value = "实际金额")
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
	 * 关联ID
	 */
	@ApiModelProperty(value = "关联ID")
	private String associateId;
	/**
	 * 订单状态 0 正常 1 退款
	 */
	@ApiModelProperty(value = "订单状态 0 正常 1 退款")
	private Integer orderStatus;
	/**
	 * 支付方式 0 PGP 1 信用卡
	 */
	@ApiModelProperty(value = "支付方式 0 PGP 1 信用卡")
	private Integer payType;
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
	 * 结算状态 0 未结算 1 已结算
	 */
	@ApiModelProperty(value = "结算状态 0 未结算 1 已结算")
	private Integer withdrawStatus;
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
	 * 訂單類型 0 普通訂單 1 商家訂單
	 */
	@ApiModelProperty(value = "訂單類型 0 普通訂單 1 商家訂單")
	private Integer orderType;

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
	 * 商家活動ID
	 */
	@ApiModelProperty(value = "商家活動ID")
	private Long merchantDiscountId;

	/**
	 * PT抵扣活動ID
	 */
	@ApiModelProperty(value = "PT抵扣活動ID")
	private Long ptDiscountId;
}
