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
 * 直播隨機禮物实体类
 *
 * @author BladeX
 * @since 2022-11-07
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class LiveRandomGiftExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                private Long id;
                                /**
         * 礼物名称
         */
                    @ExcelProperty(value = "礼物名称")
                    private String name;
                                /**
         * 价值
         */
                    @ExcelProperty(value = "价值")
                    private BigDecimal price;
                                /**
         * 礼物图标
         */
                    @ExcelProperty(value = "礼物图标")
                    private String icon;
                                /**
         * 状态 1：启用 0：未启用
         */
                    @ExcelProperty(value = "状态 1：启用 0：未启用")
                    private Integer status;
                                /**
         * 排序
         */
                    @ExcelProperty(value = "排序")
                    private Integer sort;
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
                                /**
         * 操作人
         */
                    @ExcelProperty(value = "操作人")
                    private String operator;


    }
