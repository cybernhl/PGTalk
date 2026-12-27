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
import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.im.excel.converters.LocalDateTimeConverter;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 簡訊記錄詳情实体类
 *
 * @author BladeX
 * @since 2021-09-24
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class RegisterActivitySmsRecordsDetailExcelVo implements Serializable {

	/**
	 * 用戶ID
	 */
	@ExcelProperty(value = " 用戶ID")
	private Long userId;
	/**
	 * 電話
	 */
	@ExcelProperty(value = "電話")
	private String mobile;

	/**
	 * 發送内容
	 */
	@ExcelProperty(value = "簡訊內容")
	private String content;
	/**
	 * 發送時間
	 */
	@ExcelProperty(value = "發送時間",converter = LocalDateTimeConverter.class)
	private LocalDateTime createTime;
}
