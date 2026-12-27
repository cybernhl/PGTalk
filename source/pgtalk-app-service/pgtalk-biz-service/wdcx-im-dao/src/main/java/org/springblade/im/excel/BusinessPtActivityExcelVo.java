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
 * PT活动实体类
 *
 * @author BladeX
 * @since 2021-09-02
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class BusinessPtActivityExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                private Long id;
                                /**
         * 活动名称
         */
                    @ExcelProperty(value = "活动名称")
                    private String activityName;
                                /**
         * 活动介绍
         */
                    @ExcelProperty(value = "活动介绍")
                    private String activityDesc;
                                /**
         * 参与店家
         */
                    @ExcelProperty(value = "参与店家")
                    private String participant;
                                /**
         * 开始时间
         */
                    @ExcelProperty(value = "开始时间", converter = LocalDateTimeConverter.class)
                    private LocalDateTime startTime;
                                /**
         * 结束时间
         */
                    @ExcelProperty(value = "结束时间", converter = LocalDateTimeConverter.class)
                    private LocalDateTime endTime;
                                /**
         * pgp占比
         */
                    @ExcelProperty(value = "pgp占比")
                    private Integer pgpProportion;
                                /**
         * pt占比
         */
                    @ExcelProperty(value = "pt占比")
                    private Integer ptProportion;
                                /**
         * 店家占比
         */
                    @ExcelProperty(value = "店家占比")
                    private Integer businessProportion;
                                /**
         * 状态 1：启用 0：未启用
         */
                    @ExcelProperty(value = "状态 1：启用 0：未启用")
                    private Integer status;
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
                                /**
         * 操作人
         */
                    @ExcelProperty(value = "操作人")
                    private String operator;
    

    }
