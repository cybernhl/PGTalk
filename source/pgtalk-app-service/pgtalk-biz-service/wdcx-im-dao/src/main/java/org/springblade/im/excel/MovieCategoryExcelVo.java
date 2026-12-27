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
 * 電影分类表实体类
 *
 * @author BladeX
 * @since 2022-03-08
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class MovieCategoryExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                    /**
         * 分類表ID
         */
                    @ExcelProperty(value = "分類表ID")
                    private Long id;
                                /**
         * 父ID
         */
                    @ExcelProperty(value = "父ID")
                    private Long pid;
                                /**
         * 分類名稱
         */
                    @ExcelProperty(value = "分類名稱")
                    private String cateName;
                                /**
         * 排序
         */
                    @ExcelProperty(value = "排序")
                    private Integer sort;
                                /**
         * 圖標
         */
                    @ExcelProperty(value = "圖標")
                    private String pic;
                                /**
         * 是否顯示 0 不顯示 1 顯示
         */
                    @ExcelProperty(value = "是否顯示 0 不顯示 1 顯示")
                    private Boolean isShow;
                                /**
         * 添加时间
         */
                    @ExcelProperty(value = "添加时间", converter = LocalDateTimeConverter.class)
                    private LocalDateTime createTime;
                                /**
         * 更新时间
         */
                    @ExcelProperty(value = "更新时间", converter = LocalDateTimeConverter.class)
                    private LocalDateTime updateTime;
                                /**
         * 是否删除 0 否 1 是
         */
                    @ExcelProperty(value = "是否删除 0 否 1 是")
                    private Integer isDelete;
                                /**
         * 操作人
         */
                    @ExcelProperty(value = "操作人")
                    private String operator;
    

    }
