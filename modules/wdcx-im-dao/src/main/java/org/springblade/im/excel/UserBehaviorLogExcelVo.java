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
 * 用户行为日志实体类
 *
 * @author BladeX
 * @since 2021-08-23
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class UserBehaviorLogExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                    /**
         * 编号
         */
                    @ExcelProperty(value = "编号")
                    private Long id;
                                /**
         * 用户ID
         */
                    @ExcelProperty(value = "用户ID")
                    private Long userId;
                                /**
         * 设备类型 1 android 2 ios
         */
                    @ExcelProperty(value = "设备类型 1 android 2 ios")
                    private Integer device;
                                /**
         * 日志地址
         */
                    @ExcelProperty(value = "日志地址")
                    private String logUrl;
                                /**
         * 时间
         */
                    @ExcelProperty(value = "时间")
                    private String logTime;
                                /**
         * 创建时间
         */
                    @ExcelProperty(value = "创建时间", converter = LocalDateTimeConverter.class)
                    private LocalDateTime createTime;
    

    }
