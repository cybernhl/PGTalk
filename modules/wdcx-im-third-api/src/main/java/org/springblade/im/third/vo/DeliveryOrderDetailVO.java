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
package org.springblade.im.third.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 外送订单详情实体类
 *
 * @author BladeX
 * @since 2021-09-17
 */
@Data
@ApiModel(value = "DeliveryOrderDetailVO对象", description = "外送订单详情")
public class DeliveryOrderDetailVO implements Serializable {

	@ApiModelProperty(value = "订单ID")
	private Long id;

	@ApiModelProperty(value = "商家id")
	private Long businessId;

	@ApiModelProperty(value = "平台订单号")
	private String platformOrderNo;

	@ApiModelProperty(value = "用户id")
	private Long userId;

	@ApiModelProperty(value = "外送订单号")
	private String transactionId;

	@ApiModelProperty(value = "报价")
	private BigDecimal quotation;

	@ApiModelProperty(value = "优先费用")
	private BigDecimal tips;

	@ApiModelProperty(value = "平台服务费")
	private BigDecimal platformServiceCharge;

	@ApiModelProperty(value = "订单总费用")
	private BigDecimal orderTotal;

	@ApiModelProperty(value = "实付订单总金额")
	private BigDecimal paymentAmountTotal;

	@ApiModelProperty(value = "折扣金额")
	private BigDecimal discount;

	@ApiModelProperty(value = "PT折扣金额")
	private BigDecimal ptDiscountMoney;

	@ApiModelProperty(value = "服务类型")
	private String serviceType;

	@ApiModelProperty(value = "车型")
	private String carModel;

	@ApiModelProperty(value = "附加服务")
	private String specialRequests;

	@ApiModelProperty(value = "联系人")
	private String contactName;

	@ApiModelProperty(value = "联系方式")
	private String contactPhone;

	@ApiModelProperty(value = "地点")
	private String address;

	@ApiModelProperty(value = "司机Id")
	private String driverId;

	@ApiModelProperty(value = "司机信息")
	private String driverInfo;

	@ApiModelProperty(value = "共享链接")
	private String shareLink;

	@ApiModelProperty(value = "交货信息")
	private String deliveries;

	@ApiModelProperty(value = "外送类型 0 即时订单 1 预约订单")
	private Integer deliveryType;

	@ApiModelProperty(value = "预约时间")
	private LocalDateTime scheduleTime;

	@ApiModelProperty(value = "订单状态")
	private String orderStatus;

	@ApiModelProperty(value = "支付状态")
	private Integer payStatus;

	@ApiModelProperty(value = "支付时间")
	private LocalDateTime payTime;

	@ApiModelProperty(value = "订单完成时间")
	private LocalDateTime completeTime;

	@ApiModelProperty(value = "创建时间")
	private LocalDateTime createTime;

	@ApiModelProperty(value = "支付方式 0 PGP 1 信用卡")
	private Integer payType;

	@ApiModelProperty(value = "备注")
	private String remark;

	@ApiModelProperty(value = "市场")
	private String market;

}
