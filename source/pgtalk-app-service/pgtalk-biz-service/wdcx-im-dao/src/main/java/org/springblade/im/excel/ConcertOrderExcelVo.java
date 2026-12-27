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
 * 演唱會訂單实体类
 *
 * @author BladeX
 * @since 2022-02-09
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class ConcertOrderExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                    /**
         * 票據號
         */
                    @ExcelProperty(value = "票據號")
                    private String id;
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
         * 門票ID
         */
                    @ExcelProperty(value = "門票ID")
                    private Long ticketId;
                                /**
         * 門票類型 0 會員票 1 學生票 2 校外票
         */
                    @ExcelProperty(value = "門票類型 0 會員票 1 學生票 2 校外票")
                    private Integer ticketType;
                                /**
         * 售價
         */
                    @ExcelProperty(value = "售價")
                    private BigDecimal price;
                                /**
         * 優惠金額
         */
                    @ExcelProperty(value = "優惠金額")
                    private BigDecimal discount;
                                /**
         * 用戶實際支付金額
         */
                    @ExcelProperty(value = "用戶實際支付金額")
                    private BigDecimal realMoney;
                                /**
         * 公司承担金额
         */
                    @ExcelProperty(value = "公司承担金额")
                    private BigDecimal companyBearMoney;
                                /**
         * 商家承担金额
         */
                    @ExcelProperty(value = "商家承担金额")
                    private BigDecimal merchantBearMoney;
                                /**
         * 商家实际到账金额
         */
                    @ExcelProperty(value = "商家实际到账金额")
                    private BigDecimal merchantRealMoney;
                                /**
         * 优惠折扣活动后用户给支付金额
         */
                    @ExcelProperty(value = "优惠折扣活动后用户给支付金额")
                    private BigDecimal userPayAfterDiscount;
                                /**
         * 商家优惠折扣活动后到账金额
         */
                    @ExcelProperty(value = "商家优惠折扣活动后到账金额")
                    private BigDecimal merchantMoneyAfterDiscount;
                                /**
         * PT抵扣商家承担金额
         */
                    @ExcelProperty(value = "PT抵扣商家承担金额")
                    private BigDecimal ptMerchantBearMoney;
                                /**
         * 用户PT折扣金额
         */
                    @ExcelProperty(value = "用户PT折扣金额")
                    private BigDecimal ptDiscountMoney;
                                /**
         * PT活动公司承担金额
         */
                    @ExcelProperty(value = "PT活动公司承担金额")
                    private BigDecimal ptCompanyBearMoney;
                                /**
         * 支付類型 0 PGP 1 信用卡
         */
                    @ExcelProperty(value = "支付類型 0 PGP 1 信用卡")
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
         * 門票狀態 0 待使用 1 已使用 2 已過期
         */
                    @ExcelProperty(value = "門票狀態 0 待使用 1 已使用 2 已過期")
                    private Integer ticketStatus;
                                /**
         * 使用時間
         */
                    @ExcelProperty(value = "使用時間", converter = LocalDateTimeConverter.class)
                    private LocalDateTime usageTime;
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
