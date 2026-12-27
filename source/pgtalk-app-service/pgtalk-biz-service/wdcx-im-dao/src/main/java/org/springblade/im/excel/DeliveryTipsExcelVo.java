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
package org.springblade.im.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;
import org.springblade.im.excel.converters.LocalDateTimeConverter;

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
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class DeliveryTipsExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ExcelProperty(value = "主键")
	private Long id;
	/**
	 * 用户ID
	 */
	@ExcelProperty(value = "用户ID")
	private Long userId;
	/**
	 * 商家ID
	 */
	@ExcelProperty(value = "商家ID")
	private Long businessId;
	/**
	 * 平台订单号
	 */
	@ExcelProperty(value = "平台订单号")
	private String orderId;
	/**
	 * 外送平台订单号
	 */
	@ExcelProperty(value = "外送平台订单号")
	private String transactionId;
	/**
	 * 实付优先费
	 */
	@ExcelProperty(value = "实付优先费")
	private BigDecimal tips;
	/**
	 * 小计
	 */
	@ExcelProperty(value = "小计")
	private BigDecimal subTotal;
	/**
	 * 优先费总额
	 */
	@ExcelProperty(value = "优先费总额")
	private BigDecimal tipsTotal;
	/**
	 * 折扣金额
	 */
	@ExcelProperty(value = "折扣金额")
	private BigDecimal discount;
	/**
	 * 公司承担金额
	 */
	@ExcelProperty(value = "公司承担金额")
	private BigDecimal companyBearMoney;
	/**
	 * 商家承担金额
	 */
	@ExcelProperty(value = "商家承担金额")
	private BigDecimal merchantBearMoney;
	/**
	 * 优惠折扣活动后用户给支付金额
	 */
	@ExcelProperty(value = "优惠折扣活动后用户给支付金额")
	private BigDecimal userPayAfterDiscount;
	/**
	 * 优惠折扣活动后商家到账金额
	 */
	@ExcelProperty(value = "优惠折扣活动后商家到账金额")
	private BigDecimal merchantMoneyAfterDiscount;
	/**
	 * PT折扣金额
	 */
	@ExcelProperty(value = "PT折扣金额")
	private BigDecimal ptDiscountMoney;
	/**
	 * PT活动公司承担金额
	 */
	@ExcelProperty(value = "PT活动公司承担金额")
	private BigDecimal ptCompanyBearMoney;
	/**
	 * PT活动商家承担金额
	 */
	@ExcelProperty(value = "PT活动商家承担金额")
	private BigDecimal ptMerchantBearMoney;
	/**
	 * 实付金额
	 */
	@ExcelProperty(value = "实付金额")
	private BigDecimal paymentAmount;
	/**
	 * 商家实际到账金额
	 */
	@ExcelProperty(value = "商家实际到账金额")
	private BigDecimal merchantRealMoney;
	/**
	 * 支付方式 0 PGP 1 信用卡
	 */
	@ExcelProperty(value = "支付方式 0 PGP 1 信用卡")
	private Integer payType;
	/**
	 * 支付状态 0 待支付 1 成功 2 失败 3 取消
	 */
	@ExcelProperty(value = "支付状态 0 待支付 1 成功 2 失败 3 取消")
	private Integer payStatus;
	/**
	 * 关联id
	 */
	@ExcelProperty(value = "关联id")
	private String associateId;
	/**
	 * 支付时间
	 */
	@ExcelProperty(value = "支付时间", converter = LocalDateTimeConverter.class)
	private LocalDateTime payTime;
	/**
	 * 创建时间
	 */
	@ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
	private LocalDateTime createTime;
	/**
	 * 更新时间
	 */
	@ExcelProperty(value = "更新时间", converter = LocalDateTimeConverter.class)
	private LocalDateTime updateTime;


}
