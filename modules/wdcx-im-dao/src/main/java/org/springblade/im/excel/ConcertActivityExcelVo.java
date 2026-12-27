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


import java.time.LocalDate;


import java.time.LocalDateTime;
import java.io.Serializable;

import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import org.springblade.common.constant.CommonConstant;
import org.springblade.im.excel.converters.LocalDateTimeConverter;
import org.springblade.im.excel.converters.TimestampStringConverter;

/**
 * 演唱會活動实体类
 *
 * @author BladeX
 * @since 2022-02-09
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class ConcertActivityExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ExcelProperty(value = "主鍵")
	private Long id;
	/**
	 * 活動名
	 */
	@ExcelProperty(value = "活動名")
	private String name;
	/**
	 * 商家ID
	 */
	@ExcelProperty(value = "商家ID")
	private Long businessId;
	/**
	 * 檢票用戶
	 */
	@ExcelProperty(value = "檢票用戶")
	private String wicketUser;
	/**
	 * 主播ID
	 */
	@ExcelProperty(value = "主播ID")
	private Long anchorId;
	/**
	 * 封面
	 */
	@ExcelProperty(value = "封面")
	private String cover;
	/**
	 * banner位
	 */
	@ExcelProperty(value = "banner位")
	private String banner;
	/**
	 * 機構
	 */
	@ExcelProperty(value = "機構")
	private String institution;
	/**
	 * 活動地址
	 */
	@ExcelProperty(value = "活動地址")
	private String address;
	/**
	 * 活動介紹
	 */
	@ExcelProperty(value = "活動介紹")
	private String introduce;
	/**
	 * 注意事項
	 */
	@ExcelProperty(value = "注意事項")
	private String attentionDesc;
	/**
	 * 郵件模板
	 */
	@ExcelProperty(value = "郵件模板")
	private String mailTemplate;
	/**
	 * 活動日期
	 */
	@ExcelProperty(value = "活動日期")
	private String activityDate;
	/**
	 * 開始時間
	 */
	@ExcelProperty(value = "開始時間")
	private String  beginTime;
	/**
	 * 結束時間
	 */
	@ExcelProperty(value = "結束時間")
	private String endTime;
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
