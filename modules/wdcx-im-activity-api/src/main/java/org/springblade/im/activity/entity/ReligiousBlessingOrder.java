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
 * 宗教祈福訂單实体类
 *
 * @author BladeX
 * @since 2022-01-06
 */
@Data
@TableName("im_religious_blessing_order")
@ApiModel(value = "ReligiousBlessingOrder对象", description = "宗教祈福訂單")
public class ReligiousBlessingOrder implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 訂單號
	 */
	@TableId(value = "id", type = IdType.INPUT)
	@ApiModelProperty(value = "訂單號")
	private String id;
	/**
	 * 商家ID
	 */
	@ApiModelProperty(value = "商家ID")
	private Long businessId;
	/**
	 * 寺廟ID
	 */
	@ApiModelProperty(value = "寺廟ID")
	private Long templeId;
	/**
	 * 用戶ID
	 */
	@ApiModelProperty(value = "用戶ID")
	private Long userId;
	/**
	 * 數量
	 */
	@ApiModelProperty(value = "數量")
	private Integer quantity;
	/**
	 * 價格
	 */
	@ApiModelProperty(value = "價格")
	private BigDecimal price;
	/**
	 * 總價
	 */
	@ApiModelProperty(value = "總價")
	private BigDecimal totalPrice;
	/**
	 * 支付方式 0 PGP 1 信用卡
	 */
	@ApiModelProperty(value = "支付方式 0 PGP 1 信用卡")
	private Integer payType;
	/**
	 * 支付狀態 0 待支付 1 支付成功 2 支付失敗 3 支付取消
	 */
	@ApiModelProperty(value = "支付狀態 0 待支付 1 支付成功 2 支付失敗 3 支付取消")
	private Integer payStatus;
	/**
	 * 支付時間
	 */
	@ApiModelProperty(value = "支付時間")
	private LocalDateTime payTime;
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

}
