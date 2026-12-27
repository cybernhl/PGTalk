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
package org.springblade.im.movie.entity;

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
 * 影片購買記錄实体类
 *
 * @author BladeX
 * @since 2021-10-25
 */
@Data
@TableName("im_movie_buy_records")
@ApiModel(value = "MovieBuyRecords对象", description = "影片購買記錄")
public class MovieBuyRecords implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 影片Id
	 */
	@ApiModelProperty(value = "影片Id")
	private Long movieId;
	/**
	 * 集數
	 */
	@ApiModelProperty(value = "集數")
	private Integer episodeNumber;
	/**
	 * 選集Id
	 */
	@ApiModelProperty(value = "選集Id")
	private Long movieSetId;
	/**
	 * 支付金額
	 */
	@ApiModelProperty(value = "支付金額")
	private BigDecimal payMoney;
	/**
	 * 支付類型 0 PGP 1 信用卡
	 */
	@ApiModelProperty(value = "支付類型 0 PGP 1 信用卡 2 鑽石")
	private Integer payType;
	/**
	 * 用戶Id
	 */
	@ApiModelProperty(value = "用戶Id")
	private Long userId;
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
	 * 訂單狀態 0 未完成 1 支付成功
	 */
	@ApiModelProperty(value = "訂單狀態 0 未完成 1 支付成功")
	private Integer status;
	/**
	 * 訂單號
	 */
	@ApiModelProperty(value = "訂單號")
	private String orderNo;
	/**
	 * 实付订单总金额
	 */
	@ApiModelProperty(value = "订单总金额")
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
	 * PT活动商家承担金额
	 */
	@ApiModelProperty(value = "PT活动商家承担金额")
	private BigDecimal ptMerchantBearMoney;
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
	 * 商家Id
	 */
	@ApiModelProperty(value = "商家Id")
	private Long businessId;
	/**
	 * 信用卡訂單號
	 */
	@ApiModelProperty(value = "信用卡訂單號")
	private String transactionId;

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
