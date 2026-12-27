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
import java.time.LocalDateTime;

/**
 *  表情实体类
 *
 * @author BladeX
 * @since 2021-09-10
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class EmoticonsExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                private Integer id;
                                /**
         * 表情名稱
         */
                    @ExcelProperty(value = "表情名稱")
                    private String emoticonsName;
                                /**
         * 縮略圖
         */
                    @ExcelProperty(value = "縮略圖")
                    private String imageUrl;
                                /**
         * 搜尋Tags
         */
                    @ExcelProperty(value = "搜尋Tags")
                    private String tag;
                                /**
         * 狀態
         */
                    @ExcelProperty(value = "狀態")
                    private Integer status;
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
                                /**
         * 修改人
         */
                    @ExcelProperty(value = "修改人")
                    private String operator;


    }
