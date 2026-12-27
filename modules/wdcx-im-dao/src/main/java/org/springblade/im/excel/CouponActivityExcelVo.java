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
 * 優惠券活動实体类
 *
 * @author BladeX
 * @since 2022-02-16
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class CouponActivityExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                    /**
         * 主鍵
         */
                    @ExcelProperty(value = "主鍵")
                    private Long  id;
                                /**
         * 模板ID
         */
                    @ExcelProperty(value = "模板ID")
                    private String templateId;
                                /**
         * 活動名
         */
                    @ExcelProperty(value = "活動名")
                    private String name;
                                /**
         * 封面
         */
                    @ExcelProperty(value = "封面")
                    private String cover;
                                /**
         * 活動說明
         */
                    @ExcelProperty(value = "活動說明")
                    private String activityDesc;
                                /**
         * 開始時間
         */
                    @ExcelProperty(value = "開始時間", converter = LocalDateTimeConverter.class)
                    private LocalDateTime beginTime;
                                /**
         * 結束時間
         */
                    @ExcelProperty(value = "結束時間", converter = LocalDateTimeConverter.class)
                    private LocalDateTime endTime;
                                /**
         * 發放方式 0 後台贈送 1 通用 2 兌換 3 任務 4 購買
         */
                    @ExcelProperty(value = "發放方式 0 後台贈送 1 通用 2 兌換 3 任務 4 購買")
                    private Integer giveType;
                                /**
         * 發放規則
         */
                    @ExcelProperty(value = "發放規則")
                    private String giveRule;
                                /**
         * 發行量
         */
                    @ExcelProperty(value = "發行量")
                    private Integer amount;
                                /**
         * 庫存
         */
                    @ExcelProperty(value = "庫存")
                    private Integer stock;
                                /**
         * 券碼類型 0 系統生成 1 通用券碼
         */
                    @ExcelProperty(value = "券碼類型 0 系統生成 1 通用券碼")
                    private Integer codeType;
                                /**
         * 領取限制
         */
                    @ExcelProperty(value = "領取限制")
                    private Integer giveLimit;
                                /**
         * 狀態 0 待發佈 1 已發佈 2 關閉 3 已過期
         */
                    @ExcelProperty(value = "狀態 0 待發佈 1 已發佈 2 關閉 3 已過期")
                    private Integer status;
                                /**
         * 排序
         */
                    @ExcelProperty(value = "排序")
                    private Integer sort;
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
