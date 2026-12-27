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
 * 遊戲活动实体类
 *
 * @author BladeX
 * @since 2022-11-02
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class GameActivityExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ExcelProperty(value = "主键")
	private Long id;
	/**
	 * 标题
	 */
	@ExcelProperty(value = "标题")
	private String title;
	/**
	 * 封面
	 */
	@ExcelProperty(value = "封面")
	private String cover;
	/**
	 * 遊戲地址
	 */
	@ExcelProperty(value = "遊戲地址")
	private String gameUrl;
	/**
	 * 开始时间
	 */
	@ExcelProperty(value = "开始时间", converter = LocalDateTimeConverter.class)
	private LocalDateTime startTime;
	/**
	 * 结束时间
	 */
	@ExcelProperty(value = "结束时间", converter = LocalDateTimeConverter.class)
	private LocalDateTime endTime;
	/**
	 * 狀態 0 禁用 1 啟用
	 */
	@ExcelProperty(value = "狀態 0 禁用 1 啟用")
	private Integer status;
	/**
	 * 排序
	 */
	@ExcelProperty(value = "排序")
	private Integer sort;
	/**
	 * 操作人
	 */
	@ExcelProperty(value = "操作人")
	private String operator;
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


}
