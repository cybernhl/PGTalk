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
 * 外送订单实体类
 *
 * @author BladeX
 * @since 2021-09-17
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class DeliveryOrderExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ExcelProperty(value = "主鍵")
	private Long id;
	/**
	 * 平台订单号
	 */
	@ExcelProperty(value = "平台订单号")
	private String platformOrderNo;
	/**
	 * 用户id
	 */
	@ExcelProperty(value = "用户id")
	private Long userId;
	/**
	 * 商家ID
	 */
	@ExcelProperty(value = "商家ID")
	private Long businessId;
	/**
	 * 订单号
	 */
	@ExcelProperty(value = "订单号")
	private String transactionId;
	/**
	 * 市场
	 */
	@ExcelProperty(value = "市场")
	private String market;
	/**
	 * 货币
	 */
	@ExcelProperty(value = "货币")
	private String currency;
	/**
	 * 优先费用
	 */
	@ExcelProperty(value = "优先费用")
	private BigDecimal tips;
	/**
	 * 订单金额
	 */
	@ExcelProperty(value = "订单金额")
	private BigDecimal quotation;
	/**
	 * 平台服务费
	 */
	@ExcelProperty(value = "平台服务费")
	private BigDecimal platformServiceCharge;
	/**
	 * 订单总费用
	 */
	@ExcelProperty(value = "订单总费用")
	private BigDecimal orderTotal;
	/**
	 * 实付订单总金额
	 */
	@ExcelProperty(value = "实付订单总金额")
	private BigDecimal paymentAmountTotal;
	/**
	 * 折扣金额
	 */
	@ExcelProperty(value = "折扣金额")
	private BigDecimal discount;
	/**
	 * 实付金额
	 */
	@ExcelProperty(value = "实付金额")
	private BigDecimal paymentAmount;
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
	 * 商家实际到账金额
	 */
	@ExcelProperty(value = "商家实际到账金额")
	private BigDecimal merchantRealMoney;
	/**
	 * 服务类型id
	 */
	@ExcelProperty(value = "服务类型id")
	private Long serviceTypeId;
	/**
	 * 服务类型
	 */
	@ExcelProperty(value = "服务类型")
	private String serviceType;
	/**
	 * 附加服务
	 */
	@ExcelProperty(value = "附加服务")
	private String specialRequests;
	/**
	 * 联系人
	 */
	@ExcelProperty(value = "联系人")
	private String contactName;
	/**
	 * 联系方式
	 */
	@ExcelProperty(value = "联系方式")
	private String contactPhone;
	/**
	 * 地点
	 */
	@ExcelProperty(value = "地点")
	private String address;
	/**
	 * 司机Id
	 */
	@ExcelProperty(value = "司机Id")
	private String driverId;
	/**
	 * 司机信息
	 */
	@ExcelProperty(value = "司机信息")
	private String driverInfo;
	/**
	 * 共享链接
	 */
	@ExcelProperty(value = "共享链接")
	private String shareLink;
	/**
	 * 交货信息
	 */
	@ExcelProperty(value = "交货信息")
	private String deliveries;
	/**
	 * 支付方式
	 */
	@ExcelProperty(value = "支付方式")
	private Integer payType;
	/**
	 * 外送类型 0 即时订单 1 预约订单
	 */
	@ExcelProperty(value = "外送类型 0 即时订单 1 预约订单")
	private Integer deliveryType;
	/**
	 * 预约时间
	 */
	@ExcelProperty(value = "预约时间", converter = LocalDateTimeConverter.class)
	private LocalDateTime scheduleTime;
	/**
	 * 上一个订单号
	 */
	@ExcelProperty(value = "上一个订单号")
	private String prevTransactionId;
	/**
	 * 订单状态
	 */
	@ExcelProperty(value = "订单状态")
	private String orderStatus;
	/**
	 * 订单状态备注
	 */
	@ExcelProperty(value = "订单状态备注")
	private String orderStatusDesc;
	/**
	 * 支付状态
	 */
	@ExcelProperty(value = "支付状态")
	private Integer payStatus;
	/**
	 * 备注
	 */
	@ExcelProperty(value = "备注")
	private String remark;
	/**
	 * 支付时间
	 */
	@ExcelProperty(value = "支付时间", converter = LocalDateTimeConverter.class)
	private LocalDateTime payTime;
	/**
	 * 订单完成时间
	 */
	@ExcelProperty(value = "订单完成时间", converter = LocalDateTimeConverter.class)
	private LocalDateTime completeTime;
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
