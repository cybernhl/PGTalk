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
 * 实体类
 *
 * @author BladeX
 * @since 2021-10-21
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class MovieSetExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long id;
	/**
	 * 影片Id
	 */
	@ExcelProperty(value = "影片Id")
	private Long movieId;
	/**
	 * 選集標題
	 */
	@ExcelProperty(value = "選集標題")
	private String movieSetTitle;
	/**
	 * 選集封面
	 */
	@ExcelProperty(value = "選集封面")
	private String movieSetCover;
	/**
	 * 價格設定
	 */
	@ExcelProperty(value = "價格設定")
	private BigDecimal movieSetPrice;
	/**
	 * 選集影片
	 */
	@ExcelProperty(value = "選集影片")
	private String movieSetUrl;
	/**
	 * 创建时间
	 */
	@ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
	private LocalDateTime createTime;
	/**
	 * 修改时间
	 */
	@ExcelProperty(value = "修改时间", converter = LocalDateTimeConverter.class)
	private LocalDateTime updateTime;
	/**
	 * 操作人
	 */
	@ExcelProperty(value = "操作人")
	private String operator;


}
