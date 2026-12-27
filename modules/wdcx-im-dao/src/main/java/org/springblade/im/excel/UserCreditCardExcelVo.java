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
 * 信用卡实体类
 *
 * @author BladeX
 * @since 2021-09-11
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class UserCreditCardExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                    /**
         * 主键
         */
                    @ExcelProperty(value = "主键")
                    private Long id;
                                /**
         * 用户id
         */
                    @ExcelProperty(value = "用户id")
                    private Long userId;
                                /**
         * 卡号
         */
                    @ExcelProperty(value = "卡号")
                    private String cardNo;
                                /**
         * 名称
         */
                    @ExcelProperty(value = "名称")
                    private String cardName;
                                /**
         * 备注
         */
                    @ExcelProperty(value = "备注")
                    private String remark;
                                /**
         * 有效年份
         */
                    @ExcelProperty(value = "有效年份")
                    private String year;
                                /**
         * 有效月份
         */
                    @ExcelProperty(value = "有效月份")
                    private String month;
                                /**
         * 安全码
         */
                    @ExcelProperty(value = "安全码")
                    private String securityCode;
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
         * 排序
         */
                    @ExcelProperty(value = "排序")
                    private Integer sort;
    

    }
