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
 * 優惠券模板实体类
 *
 * @author BladeX
 * @since 2022-02-16
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class CouponTemplateExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                    /**
         * 模板ID
         */
                    @ExcelProperty(value = "模板ID")
                    private String id;
                                /**
         * 券名
         */
                    @ExcelProperty(value = "券名")
                    private String name;
                                /**
         * logo
         */
                    @ExcelProperty(value = "logo")
                    private String logo;
                                /**
         * 使用說明
         */
                    @ExcelProperty(value = "使用說明")
                    private String useDesc;
                                /**
         * 注意事項
         */
                    @ExcelProperty(value = "注意事項")
                    private String attentionDesc;
                                /**
         * 優惠券分類 0 立減 1 滿減
         */
                    @ExcelProperty(value = "優惠券分類 0 立減 1 滿減")
                    private Integer category;
                                /**
         * 優惠券折扣規則
         */
                    @ExcelProperty(value = "優惠券折扣規則")
                    private String dicountRule;
                                /**
         * 有效期類型 1 固定日期 2 領取日開始計算
         */
                    @ExcelProperty(value = "有效期類型 1 固定日期 2 領取日開始計算")
                    private Integer periodType;
                                /**
         * 有效期（天）
         */
                    @ExcelProperty(value = "有效期（天）")
                    private String periodLimit;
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
         * 使用限制 0 通用 1 店家
         */
                    @ExcelProperty(value = "使用限制 0 通用 1 店家")
                    private Integer useLimit;
                                /**
         * 限制規則
         */
                    @ExcelProperty(value = "限制規則")
                    private String useRule;
                                /**
         * 優惠互斥 0 不與其他優惠共用 1 與商家優惠共用
         */
                    @ExcelProperty(value = "優惠互斥 0 不與其他優惠共用 1 與商家優惠共用 ")
                    private Integer dicountExclusion;
                                /**
         * 狀態 0 待發佈 1 已發佈 2 已過期
         */
                    @ExcelProperty(value = "狀態 0 待發佈 1 已發佈 2 已過期")
                    private Integer status;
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
