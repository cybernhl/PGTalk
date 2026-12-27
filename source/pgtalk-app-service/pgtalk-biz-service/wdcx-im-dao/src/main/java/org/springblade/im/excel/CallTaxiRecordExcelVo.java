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
 * 大車隊叫車記錄实体类
 *
 * @author BladeX
 * @since 2021-12-08
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class CallTaxiRecordExcelVo implements Serializable {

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
         * 大車隊訂單號
         */
                    @ExcelProperty(value = "大車隊訂單號")
                    private String orderId;
                                /**
         * 任務編號
         */
                    @ExcelProperty(value = "任務編號")
                    private String jobId;
                                /**
         * 乘客姓名
         */
                    @ExcelProperty(value = "乘客姓名")
                    private String custName;
                                /**
         * 乘客聯絡電話
         */
                    @ExcelProperty(value = "乘客聯絡電話")
                    private String custPhone;
                                /**
         * 乘客稱謂
         */
                    @ExcelProperty(value = "乘客稱謂")
                    private String custTitle;
                                /**
         * 訂車種類 0 即時訂單 1 預約訂單
         */
                    @ExcelProperty(value = "訂車種類 0 即時訂單 1 預約訂單")
                    private Integer srvType;
                                /**
         * 訂車數量
         */
                    @ExcelProperty(value = "訂車數量")
                    private Integer amount;
                                /**
         * 訂車時間
         */
                    @ExcelProperty(value = "訂車時間", converter = LocalDateTimeConverter.class)
                    private LocalDateTime bookTime;
                                /**
         * 訂車地址
         */
                    @ExcelProperty(value = "訂車地址")
                    private String address;
                                /**
         * 目標地址
         */
                    @ExcelProperty(value = "目標地址")
                    private String targetAddr;
                                /**
         * 備註
         */
                    @ExcelProperty(value = "備註")
                    private String memo;
                                /**
         * 付款方式 1 信用卡 2 乘車券 7 linepay 32 綁定付款 33 車上實體信用卡
         */
                    @ExcelProperty(value = "付款方式 1 信用卡 2 乘車券 7 linepay 32 綁定付款 33 車上實體信用卡")
                    private Integer paidType;
                                /**
         * 特殊需求
         */
                    @ExcelProperty(value = "特殊需求")
                    private String specOrder;
                                /**
         * 車型 1 舒適性 2 豪華型 3 商務型
         */
                    @ExcelProperty(value = "車型 1 舒適性 2 豪華型 3 商務型")
                    private Integer carType;
                                /**
         * 計價倍率
         */
                    @ExcelProperty(value = "計價倍率")
                    private Integer rate;
                                /**
         * 小費
         */
                    @ExcelProperty(value = "小費")
                    private Integer fee;
                                /**
         * 任務狀態 1 搜車中 2 查無車輛 3 等車中 4 任務進行中 5 任務完成 6 任務已取消 7 司機取消任務 8 司機等候逾時取消 9 乘客回報未上車
         */
                    @ExcelProperty(value = "任務狀態 1 搜車中 2 查無車輛 3 等車中 4 任務進行中 5 任務完成 6 任務已取消 7 司機取消任務 8 司機等候逾時取消 9 乘客回報未上車")
                    private Integer traState;
                                /**
         * 司機訊息
         */
                    @ExcelProperty(value = "司機訊息")
                    private String driverInfo;
                                /**
         * 最低費用
         */
                    @ExcelProperty(value = "最低費用")
                    private Integer minPrice;
                                /**
         * 最高費用
         */
                    @ExcelProperty(value = "最高費用")
                    private Integer maxPrice;
                                /**
         * 付款信息
         */
                    @ExcelProperty(value = "付款信息")
                    private String paymentInfo;
                                /**
         * 上車時間
         */
                    @ExcelProperty(value = "上車時間", converter = LocalDateTimeConverter.class)
                    private LocalDateTime onTime;
                                /**
         * 下車時間
         */
                    @ExcelProperty(value = "下車時間", converter = LocalDateTimeConverter.class)
                    private LocalDateTime offTime;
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
