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
 * 直播獎金池实体类
 *
 * @author BladeX
 * @since 2022-11-14
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class LiveBonusPoolExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ExcelProperty(value = "主鍵")
	private Long id;
	/**
	 * 標題
	 */
	@ExcelProperty(value = "標題")
	private String title;
	/**
	 * 圖標
	 */
	@ExcelProperty(value = "圖標")
	private String icon;
	/**
	 * 初始金額
	 */
	@ExcelProperty(value = "初始金額")
	private BigDecimal initialMoeny;
	/**
	 * 獎金池金額
	 */
	@ExcelProperty(value = "獎金池金額")
	private BigDecimal bonusPoolMoney;
	/**
	 * 說明
	 */
	@ExcelProperty(value = "說明")
	private String introduction;
	/**
	 * 狀態 0 禁用 1啟用
	 */
	@ExcelProperty(value = "狀態 0 禁用 1啟用")
	private Boolean status;
	/**
	 * 上榜門檻
	 */
	@ExcelProperty(value = "上榜門檻")
	private Long rankThreshold;
	/**
	 * 中獎規則
	 */
	@ExcelProperty(value = "中獎規則")
	private String winRule;
	/**
	 * 創建时间
	 */
	@ExcelProperty(value = "創建时间", converter = LocalDateTimeConverter.class)
	private LocalDateTime createTime;
	/**
	 * 更新时间
	 */
	@ExcelProperty(value = "更新时间", converter = LocalDateTimeConverter.class)
	private LocalDateTime updateTime;
	/**
	 * 操作人
	 */
	@ExcelProperty(value = "操作人")
	private String operator;


}
