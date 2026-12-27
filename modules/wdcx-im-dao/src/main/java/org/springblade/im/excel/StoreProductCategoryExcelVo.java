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
 * 商城商品類目管理实体类
 *
 * @author BladeX
 * @since 2022-11-10
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class StoreProductCategoryExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ExcelProperty(value = "主鍵")
	private Long id;
	/**
	 * 分類名
	 */
	@ExcelProperty(value = "分類名")
	private String name;
	/**
	 * 跳轉地址
	 */
	@ExcelProperty(value = "跳轉地址")
	private String linkUrl;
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
	 * 狀態 0 下架 1 上架
	 */
	@ExcelProperty(value = "狀態 0 下架 1 上架")
	private Boolean status;
	/**
	 * 業務類型 0 熱門 1 導航欄
	 */
	@ExcelProperty(value = "業務類型 0 熱門 1 導航欄")
	private Boolean bizType;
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
