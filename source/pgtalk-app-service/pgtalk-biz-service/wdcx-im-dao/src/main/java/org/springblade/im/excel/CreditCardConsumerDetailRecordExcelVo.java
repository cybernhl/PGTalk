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
public class CreditCardConsumerDetailRecordExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ExcelProperty(value = "主键")
	private String id;
	/**
	 * 用户ID
	 */
	@ExcelProperty(value = "用户ID")
	private Long userId;
	/**
	 * 付款金额
	 */
	@ExcelProperty(value = "付款金额")
	private BigDecimal amount;
	/**
	 * 银行卡号
	 */
	@ExcelProperty(value = "银行卡号")
	private String cardNumber;
	/**
	 * 授权码
	 */
	@ExcelProperty(value = "授权码")
	private String authCode;
	/**
	 * 平台订单号
	 */
	@ExcelProperty(value = "平台订单号")
	private String orderNo;
	/**
	 * 交易描述
	 */
	@ExcelProperty(value = "交易描述")
	private String transactionDesc;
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
	/**
	 * 交易类型 0 授权 1 取消授权 2 消费 3 退款
	 */
	@ExcelProperty(value = "交易类型 0 授权 1 取消授权 2 消费 3 退款")
	private Integer tradeType;
	/**
	 * 关联ID
	 */
	@ExcelProperty(value = "关联ID")
	private String associateId;


}
