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
 * 信用卡消费记录明细实体类
 *
 * @author BladeX
 * @since 2021-09-06
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class CreditCardConsumerRecordExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ExcelProperty(value = "信用卡消費編號")
	private String id;
	/**
	 * 用户ID
	 */
	@ExcelProperty(value = "用户ID")
	private Long userId;
	/**
	 * 对方ID
	 */
	@ExcelProperty(value = "对方ID")
	private Long destId;
	/**
	 * 订单类型 0 扫码支付 1 大车队 2 购买PGP 3 购买钻石
	 */
	@ExcelProperty(value = "訂單類型")
	private String orderType;
	/**
	 * 付款金额
	 */
	@ExcelProperty(value = "付款金額")
	private BigDecimal amount;
	/**
	 * 银行卡号
	 */
	@ExcelProperty(value = "銀行卡號")
	private String cardNumber;
	/**
	 * 銀行流水號
	 */
	@ExcelProperty(value = "銀行流水號")
	private String transactionId;
	/**
	 * 授权码
	 */
	@ExcelProperty(value = "銀行授權碼")
	private String authCode;
	/**
	 * 创建时间
	 */
	@ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
	private LocalDateTime createTime;
	/**
	 * 创建时间
	 */
	@ExcelProperty(value = "交易時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime payTime;
	/**
	 * 交易状态 0 待支付 1 支付成功 2 支付失败 3 支付取消
	 */
	@ExcelProperty(value = "支付狀態")
	private String payStatus;
	/**
	 * 交易描述
	 */
	@ExcelProperty(value = "交易描述")
	private String transactionDesc;


}
