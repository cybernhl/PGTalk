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
 * 直播機器人對話模板內容实体类
 *
 * @author BladeX
 * @since 2022-06-08
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class LiveRobotTalkTemplateContentExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ExcelProperty(value = "主键")
	private Long id;
	/**
	 * 順序
	 */
	@ExcelProperty(value = "順序")
	private Integer order;
	/**
	 * 模板id
	 */
	@ExcelProperty(value = "模板id")
	private Long templateId;
	/**
	 * 角色名
	 */
	@ExcelProperty(value = "角色名")
	private String roleName;
	/**
	 * 内容
	 */
	@ExcelProperty(value = "内容")
	private String content;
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
