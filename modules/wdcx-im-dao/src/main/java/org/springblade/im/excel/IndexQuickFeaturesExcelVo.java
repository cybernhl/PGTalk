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
 * 首頁快捷功能实体类
 *
 * @author BladeX
 * @since 2021-12-20
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class IndexQuickFeaturesExcelVo implements Serializable {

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
	 * 應用類型 0 app 1 h5
	 */
	@ExcelProperty(value = "應用類型 0 app 1 h5")
	private Integer applicationType;
	/**
	 * 安卓地址
	 */
	@ExcelProperty(value = "安卓地址")
	private String androidUrl;
	/**
	 * 蘋果地址
	 */
	@ExcelProperty(value = "蘋果地址")
	private String iosUrl;
	/**
	 * 是否開放 0 不開放 1 開放
	 */
	@ExcelProperty(value = "是否開放 0 不開放 1 開放")
	private Integer open;
	/**
	 * 開放提示
	 */
	@ExcelProperty(value = "開放提示")
	private String openRemind;
	/**
	 * 打開方式 0 内部 1 外部
	 */
	@ExcelProperty(value = "打開方式 0 内部 1 外部")
	private Integer openType;
	/**
	 * 是否攜帶token 0 否 1 是
	 */
	@ExcelProperty(value = "是否攜帶token 0 否 1 是")
	private Integer carryToken;
	/**
	 * 排序
	 */
	@ExcelProperty(value = "排序")
	private Integer sort;
	/**
	 * 是否啟用 0 不啟用 1 啟用
	 */
	@ExcelProperty(value = "是否啟用 0 不啟用 1 啟用")
	private Integer status;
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
