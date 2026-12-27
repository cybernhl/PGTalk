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
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 演唱會場次实体类
 *
 * @author BladeX
 * @since 2022-03-21
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class ConcertScheduleExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ExcelProperty(value = "主鍵")
	private Long id;
	/**
	 * 活動場次
	 */
	@ExcelProperty(value = "活動場次")
	private String schedule;
	/**
	 * 活動日期
	 */
	@ExcelProperty(value = "活動日期")
	private LocalDate activityDate;
	/**
	 * 開始時間
	 */
	@ExcelProperty(value = "開始時間")
	private String beginTime;
	/**
	 * 結束時間
	 */
	@ExcelProperty(value = "結束時間")
	private String endTime;
	/**
	 * 活動地點
	 */
	@ExcelProperty(value = "活動地點")
	private String address;
	/**
	 * 場位圖
	 */
	@ExcelProperty(value = "場位圖")
	private String seatImgs;
	/**
	 * 狀態 0 正常 1 刪除
	 */
	@ExcelProperty(value = "狀態 0 正常 1 刪除")
	private Integer isDeleted;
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
	 * 更新時間
	 */
	@ExcelProperty(value = "更新時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime updateTime;


}
