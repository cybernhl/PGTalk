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
 * 宗教祈福記錄实体类
 *
 * @author BladeX
 * @since 2022-01-06
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class ReligiousBlessingRecordExcelVo implements Serializable {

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
         * 訂單號
         */
                    @ExcelProperty(value = "訂單號")
                    private String orderNo;
                                /**
         * 祈福者姓名
         */
                    @ExcelProperty(value = "祈福者姓名")
                    private String blessingName;
                                /**
         * 祈福者地址
         */
                    @ExcelProperty(value = "祈福者地址")
                    private String blessingAddress;
                                /**
         * 祈福者電話
         */
                    @ExcelProperty(value = "祈福者電話")
                    private String blessingPhone;
                                /**
         * 祈福者性別 1 男 2 女
         */
                    @ExcelProperty(value = "祈福者性別 1 男 2 女")
                    private Integer blessingSex;
                                /**
         * 祈福者生日
         */
                    @ExcelProperty(value = "祈福者生日")
                    private String blessingBirthday;
                                /**
         * 時辰
         */
                    @ExcelProperty(value = "時辰")
                    private String blessingTime;
                                /**
         * 價格
         */
                    @ExcelProperty(value = "價格")
                    private BigDecimal price;
                                /**
         * 是否點燈 0 否 1 是
         */
                    @ExcelProperty(value = "是否點燈 0 否 1 是")
                    private Integer lightUp;
                                /**
         * 點燈圖
         */
                    @ExcelProperty(value = "點燈圖")
                    private String lightUpImgs;
                                /**
         * 到期時間
         */
                    @ExcelProperty(value = "到期時間", converter = LocalDateTimeConverter.class)
                    private LocalDateTime expiredTime;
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
