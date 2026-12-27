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
 * 演唱會退票記錄实体类
 *
 * @author BladeX
 * @since 2022-03-23
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class ConcertRefundOrderExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ExcelProperty(value = "主鍵")
	private Long id;
	/**
	 * 用戶ID
	 */
	@ExcelProperty(value = "用戶ID")
	private Long userId;
	/**
	 * 姓名
	 */
	@ExcelProperty(value = "姓名")
	private String name;
	/**
	 * 訂單號
	 */
	@ExcelProperty(value = "訂單號")
	private String orderNo;
	/**
	 * 門票類型 0 會員票 1 學生票 2 校外票 3 大型演唱會門票 4 身心障礙優惠票 5 身心障礙陪同票
	 */
	@ExcelProperty(value = "門票類型 0 會員票 1 學生票 2 校外票 3 大型演唱會門票 4 身心障礙優惠票 5 身心障礙陪同票")
	private Integer ticketType;
	/**
	 * 演唱會類型 0 校園演唱會 1 大型演唱會
	 */
	@ExcelProperty(value = "演唱會類型 0 校園演唱會 1 大型演唱會")
	private Integer concertType;
	/**
	 * 訂單金額
	 */
	@ExcelProperty(value = "訂單金額")
	private BigDecimal payment;
	/**
	 * 手續費
	 */
	@ExcelProperty(value = "手續費")
	private BigDecimal handlingFee;
	/**
	 * 退款金額
	 */
	@ExcelProperty(value = "退款金額")
	private BigDecimal refundAmount;
	/**
	 * 支付類型 0 PGP 1 信用卡
	 */
	@ExcelProperty(value = "支付類型 0 PGP 1 信用卡")
	private Integer payType;
	/**
	 * 支付時間
	 */
	@ExcelProperty(value = "支付時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime payTime;
	/**
	 * 創建時間
	 */
	@ExcelProperty(value = "創建時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime createTime;
	/**
	 * 更新時間
	 */
	@ExcelProperty(value = "更新時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime updateTime;


}
