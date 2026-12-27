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

import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import java.time.LocalDateTime;
import java.io.Serializable;

import lombok.Data;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.excel.converters.date.DateStringConverter;
import org.springblade.im.excel.converters.LocalDateTimeConverter;

/**
 * 直播活動禮物实体类
 *
 * @author BladeX
 * @since 2022-12-16
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class LiveActivityGiftExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                    /**
         * 禮物ID
         */
                    @ExcelProperty(value = "禮物ID")
                    private Long id;
                                /**
         * 活動ID
         */
                    @ExcelProperty(value = "活動ID")
                    private Long activityId;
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
         * 禮物類型 0 普通禮物 1 隨機禮物
         */
                    @ExcelProperty(value = "禮物類型 0 普通禮物 1 隨機禮物")
                    private Integer giftType;
                                /**
         * 禮物設置
         */
                    @ExcelProperty(value = "禮物設置")
                    private String giftSetting;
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
