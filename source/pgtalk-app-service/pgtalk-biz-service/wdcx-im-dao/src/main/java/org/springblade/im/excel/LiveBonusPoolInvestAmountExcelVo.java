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
import java.time.LocalDateTime;

/**
 * 獎金池投入數量实体类
 *
 * @author BladeX
 * @since 2022-11-14
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class LiveBonusPoolInvestAmountExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ExcelProperty(value = "主鍵")
	private Long id;
	/**
	 * 投入數量
	 */
	@ExcelProperty(value = "投入數量")
	private Integer amount;
	/**
	 * 圖標
	 */
	@ExcelProperty(value = "圖標")
	private String icon;
	/**
	 * 排序
	 */
	@ExcelProperty(value = "排序")
	private Integer sort;
	/**
	 * 狀態 0 禁用 1 上架
	 */
	@ExcelProperty(value = "狀態 0 禁用 1 上架")
	private Integer status;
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
