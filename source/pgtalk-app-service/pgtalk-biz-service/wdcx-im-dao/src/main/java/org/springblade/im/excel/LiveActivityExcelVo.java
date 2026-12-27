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
 * 直播榜單活動实体类
 *
 * @author BladeX
 * @since 2022-12-16
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class LiveActivityExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                    /**
         * 活動ID
         */
                    @ExcelProperty(value = "活動ID")
                    private Long id;
                                /**
         * 活動開始時間
         */
                    @ExcelProperty(value = "活動開始時間", converter = LocalDateTimeConverter.class)
                    private LocalDateTime startTime;
                                /**
         * 活動結束時間
         */
                    @ExcelProperty(value = "活動結束時間", converter = LocalDateTimeConverter.class)
                    private LocalDateTime endTime;
                                /**
         * 鑽石計數量詞
         */
                    @ExcelProperty(value = "鑽石計數量詞")
                    private String unitValue;
                                /**
         * 排序
         */
                    @ExcelProperty(value = "排序")
                    private Integer sort;
                                /**
         * 活動圖標
         */
                    @ExcelProperty(value = "活動圖標")
                    private String activityIcon;
                                /**
         * 榜單禮物廣告圖
         */
                    @ExcelProperty(value = "榜單禮物廣告圖")
                    private String giftBanner;
                                /**
         * 活動頁面詳情
         */
                    @ExcelProperty(value = "活動頁面詳情")
                    private String activityPageDetail;
                                /**
         * 狀態 0 禁用 1 啟用
         */
                    @ExcelProperty(value = "狀態 0 禁用 1 啟用")
                    private Integer status;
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
