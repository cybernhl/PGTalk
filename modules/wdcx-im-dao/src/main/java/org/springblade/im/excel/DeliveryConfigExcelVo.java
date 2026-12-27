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
 * 外送服务配置实体类
 *
 * @author BladeX
 * @since 2021-09-22
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class DeliveryConfigExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ExcelProperty(value = "主键")
	private Long id;
	/**
	 * 车型
	 */
	@ExcelProperty(value = "车型")
	private String carModel;
	/**
	 * 图标
	 */
	@ExcelProperty(value = "图标")
	private String avatar;
	/**
	 * 车型描述
	 */
	@ExcelProperty(value = "车型描述")
	private String carModelDesc;
	/**
	 * 车型规格
	 */
	@ExcelProperty(value = "车型规格")
	private String carModelStandard;
	/**
	 * 附加服务
	 */
	@ExcelProperty(value = "附加服务")
	private String specialService;
	/**
	 * 车型ID
	 */
	@ExcelProperty(value = "车型ID")
	private String carModelKey;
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
	 * 更新时间
	 */
	@ExcelProperty(value = "更新时间", converter = LocalDateTimeConverter.class)
	private LocalDateTime updateTime;


}
