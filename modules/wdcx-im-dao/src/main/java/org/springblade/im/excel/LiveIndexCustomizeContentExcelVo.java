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
 * 直播首頁自定義內容实体类
 *
 * @author BladeX
 * @since 2022-03-07
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class LiveIndexCustomizeContentExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ExcelProperty(value = "主鍵")
	private Long id;
	/**
	 * 主播ID
	 */
	@ExcelProperty(value = "主播ID")
	private Long anchorId;
	/**
	 * 主播名
	 */
	@ExcelProperty(value = "主播名")
	private String name;
	/**
	 * 頭像
	 */
	@ExcelProperty(value = "頭像")
	private String avatar;
	/**
	 * 狀態 0 停用 1 開啟
	 */
	@ExcelProperty(value = "狀態 0 停用 1 開啟")
	private Integer status;
	/**
	 * 模塊類型 1 正在熱播 2 熱門直播主
	 */
	@ExcelProperty(value = "模塊類型 1 正在熱播 2 熱門直播主")
	private Integer modelType;
	/**
	 * 排序
	 */
	@ExcelProperty(value = "排序")
	private Integer sort;
	/**
	 * 簽名
	 */
	@ExcelProperty(value = "簽名")
	private String sign;
	/**
	 * 操作人
	 */
	@ExcelProperty(value = "操作人")
	private String operator;
	/**
	 * 創建時間
	 */
	@ExcelProperty(value = "創建時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime createTime;
	/**
	 * 修改時間
	 */
	@ExcelProperty(value = "修改時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime updateTime;


}
