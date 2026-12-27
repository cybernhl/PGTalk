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
 * 用戶優惠券实体类
 *
 * @author BladeX
 * @since 2022-02-16
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class CouponExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                    /**
         * 主鍵
         */
                    @ExcelProperty(value = "主鍵")
                    private Long id;
                                /**
         * 用戶ID
         */
                    @ExcelProperty(value = "用戶ID")
                    private Long userId;
                                /**
         * 活動ID
         */
                    @ExcelProperty(value = "活動ID")
                    private Long activityId;
                                /**
         * 優惠券模板ID
         */
                    @ExcelProperty(value = "優惠券模板ID")
                    private String templateId;
                                /**
         * 券名
         */
                    @ExcelProperty(value = "券名")
                    private String couponName;
                                /**
         * 過期時間
         */
                    @ExcelProperty(value = "過期時間", converter = LocalDateTimeConverter.class)
                    private LocalDateTime expireDate;
                                /**
         * 優惠券規則
         */
                    @ExcelProperty(value = "優惠券規則")
                    private String couponRule;
                                /**
         * 券碼
         */
                    @ExcelProperty(value = "券碼")
                    private String couponCode;
                                /**
         * 狀態 0 未使用 1 已使用 2 已過期
         */
                    @ExcelProperty(value = "狀態 0 未使用 1 已使用 2 已過期")
                    private Integer status;
                                /**
         * 來源 0 後台贈送 1 主動領取 2 兌換 3 任務 4 購買
         */
                    @ExcelProperty(value = "來源 0 後台贈送 1 主動領取 2 兌換 3 任務 4 購買")
                    private Integer source;
                                /**
         * 關聯ID
         */
                    @ExcelProperty(value = "關聯ID")
                    private String associateId;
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
