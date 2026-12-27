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

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.io.Serializable;

import lombok.Data;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import org.springblade.im.excel.converters.LocalDateTimeConverter;

/**
 * 演唱會門票实体类
 *
 * @author BladeX
 * @since 2022-02-09
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class ConcertTicketExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ExcelProperty(value = "主鍵")
	private Long id;
	/**
	 * 活動ID
	 */
	@ExcelProperty(value = "活動ID")
	private Long activityId;
	/**
	 * 門票名
	 */
	@ExcelProperty(value = "門票名")
	private String ticketName;
	/**
	 * 門票類型 0 會員票 1 學生票 2 校外票
	 */
	@ExcelProperty(value = "門票類型 0 會員票 1 學生票 2 校外票")
	private Integer ticketType;
	/**
	 * 售價
	 */
	@ExcelProperty(value = "售價")
	private BigDecimal price;
	/**
	 * 門票數量
	 */
	@ExcelProperty(value = "門票數量")
	private Integer amount;
	/**
	 * 剩餘數量
	 */
	@ExcelProperty(value = "剩餘數量")
	private Integer remainNum;
	/**
	 * 注意事項
	 */
	@ExcelProperty(value = "注意事項")
	private String attentionDesc;
	/**
	 * 郵件服務商
	 */
	@ExcelProperty(value = "郵件服務商")
	private String mailService;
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
