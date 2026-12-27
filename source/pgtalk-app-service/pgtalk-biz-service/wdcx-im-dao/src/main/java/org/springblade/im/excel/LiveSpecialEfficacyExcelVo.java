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
 * 直播特效实体类
 *
 * @author BladeX
 * @since 2022-01-19
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class LiveSpecialEfficacyExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                private Integer id;
                                /**
         * 特效名稱
         */
                    @ExcelProperty(value = "特效名稱")
                    private String specialEfficacyName;
                                /**
         * 縮略圖
         */
                    @ExcelProperty(value = "縮略圖")
                    private String imageUrl;
                                /**
         * 特效類型 0 換臉 1 換背景
         */
                    @ExcelProperty(value = "特效類型 0 換臉 1 換背景")
                    private Integer specialEfficacyType;
                                /**
         * 特效url
         */
                    @ExcelProperty(value = "特效url")
                    private String specialEfficacyUrl;
                                /**
         * 狀態 0：禁用  1：启用
         */
                    @ExcelProperty(value = "狀態 0：禁用  1：启用")
                    private Integer status;
                                /**
         * 修改人
         */
                    @ExcelProperty(value = "修改人")
                    private String operator;
                                /**
         * 創建時間
         */
                    @ExcelProperty(value = "創建時間", converter = LocalDateTimeConverter.class)
                    private LocalDateTime createTime;
                                /**
         * 修改時間
         */
                    @ExcelProperty(value = "修改時間", converter = LocalDateTimeConverter.class)
                    private LocalDateTime updateTime;
    

    }
