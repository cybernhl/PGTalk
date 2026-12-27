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
 * 宗教祈福訂單实体类
 *
 * @author BladeX
 * @since 2022-01-06
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class ReligiousBlessingOrderExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                    /**
         * 訂單號
         */
                    @ExcelProperty(value = "訂單號")
                    private String id;
                                /**
         * 商家ID
         */
                    @ExcelProperty(value = "商家ID")
                    private Long businessId;
                                /**
         * 用戶ID
         */
                    @ExcelProperty(value = "用戶ID")
                    private Long userId;
                                /**
         * 價格
         */
                    @ExcelProperty(value = "價格")
                    private BigDecimal price;
                                /**
         * 總價
         */
                    @ExcelProperty(value = "總價")
                    private BigDecimal totalPrice;
                                /**
         * 支付方式 0 PGP 1 信用卡
         */
                    @ExcelProperty(value = "支付方式 0 PGP 1 信用卡")
                    private Integer payType;
                                /**
         * 支付狀態 0 待支付 1 支付成功 2 支付失敗 3 支付取消
         */
                    @ExcelProperty(value = "支付狀態 0 待支付 1 支付成功 2 支付失敗 3 支付取消")
                    private Integer payStatus;
                                /**
         * 支付時間
         */
                    @ExcelProperty(value = "支付時間", converter = LocalDateTimeConverter.class)
                    private LocalDateTime payTime;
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
