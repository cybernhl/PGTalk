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

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 实体类
 *
 * @author BladeX
 * @since 2022-11-11
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class DocumentExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                private Long id;
                                /**
         * 文档key值 创建保持唯一性
         */
                    @ExcelProperty(value = "文档key值 创建保持唯一性")
                    private String key;
                                /**
         * 文档标题
         */
                    @ExcelProperty(value = "文档标题")
                    private String title;
                            private String content;
                                /**
         * 作者
         */
                    @ExcelProperty(value = "作者")
                    private String auth;
                                /**
         * 文档创建管理员id
         */
                    @ExcelProperty(value = "文档创建管理员id")
                    private Long userid;
                            private LocalDateTime createtime;
                            private LocalDateTime updatetime;


    }
