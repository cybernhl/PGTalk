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
 * 儲值碼儲值記錄实体类
 *
 * @author BladeX
 * @since 2022-10-20
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class ThirdRechargeCodeRecordExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	@ExcelProperty(value = "平台訂單號")
	private String id;

	@ExcelProperty(value = "商戶訂單號")
	private String outTradeNo;

	@ExcelProperty(value = "用戶ID")
	private Long userId;

	@ExcelProperty(value = "商家ID")
	private Long businessId;

	@ExcelProperty(value = "應用ID")
	private String mchId;

	@ExcelProperty(value = "商戶名")
	private String mchName;

	@ExcelProperty(value = "初始金額")
	private BigDecimal initBalance;

	@ExcelProperty(value = "儲值金额")
	private BigDecimal amount;

	@ExcelProperty(value = "當前餘額")
	private BigDecimal currentBalance;

	@ExcelProperty(value = "儲值碼")
	private String rechargeCode;

	@ExcelProperty(value = "交易狀態描述")
	private String tradeStateDesc;

	@ExcelProperty(value = "儲值時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime rechargeTime;

	@ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
	private LocalDateTime createTime;
}
