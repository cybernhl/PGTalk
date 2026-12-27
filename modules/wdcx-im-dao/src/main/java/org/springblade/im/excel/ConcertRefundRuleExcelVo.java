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
 * 演唱會退票規則实体类
 *
 * @author BladeX
 * @since 2022-03-23
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class ConcertRefundRuleExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                    /**
         * 主鍵
         */
                    @ExcelProperty(value = "主鍵")
                    private Long id;
                                /**
         * 活動ID
         */
                    @ExcelProperty(value = "活動ID")
                    private Long activityId;
                                /**
         * 開始（天）
         */
                    @ExcelProperty(value = "開始（天）")
                    private Integer beginDay;
                                /**
         * 結束（天）
         */
                    @ExcelProperty(value = "結束（天）")
                    private Integer endDay;
                                /**
         * 是否可退票
         */
                    @ExcelProperty(value = "是否可退票")
                    private Boolean ifRefund;
                                /**
         * 手續費類型 0 固定 1 按比例
         */
                    @ExcelProperty(value = "手續費類型 0 固定 1 按比例")
                    private Boolean feeType;
                                /**
         * 手續費
         */
                    @ExcelProperty(value = "手續費")
                    private BigDecimal handlingFee;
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
                                /**
         * 操作人
         */
                    @ExcelProperty(value = "操作人")
                    private String operator;
    

    }
