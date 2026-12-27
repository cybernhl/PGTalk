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
 * 鑽石活动实体类
 *
 * @author BladeX
 * @since 2022-10-21
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class DiamondActivityExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                    /**
         * 主键
         */
                    @ExcelProperty(value = "主键")
                    private Long id;
                                /**
         * 标题
         */
                    @ExcelProperty(value = "标题")
                    private String title;
                                /**
         * 开始时间
         */
                    @ExcelProperty(value = "开始时间", converter = LocalDateTimeConverter.class)
                    private LocalDateTime startTime;
                                /**
         * 结束时间
         */
                    @ExcelProperty(value = "结束时间", converter = LocalDateTimeConverter.class)
                    private LocalDateTime endTime;
                                /**
         * 儲值贈送上限
         */
                    @ExcelProperty(value = "儲值贈送上限")
                    private Integer rechargeGiveLimit;
                                /**
         * 狀態 0 禁用 1 啟用
         */
                    @ExcelProperty(value = "狀態 0 禁用 1 啟用")
                    private Boolean status;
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
         * 修改时间
         */
                    @ExcelProperty(value = "修改时间", converter = LocalDateTimeConverter.class)
                    private LocalDateTime updateTime;
    

    }
