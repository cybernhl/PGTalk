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
 * 影片評論表实体类
 *
 * @author BladeX
 * @since 2022-10-27
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class MovieCommentExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                    /**
         * 評論ID
         */
                    @ExcelProperty(value = "評論ID")
                    private Long id;
                                /**
         * 影片ID
         */
                    @ExcelProperty(value = "影片ID")
                    private Long movieId;
                                /**
         * 父評論ID
         */
                    @ExcelProperty(value = "父評論ID")
                    private Long commentId;
                                /**
         * 回復評論ID
         */
                    @ExcelProperty(value = "回復評論ID")
                    private Long replyId;
                                /**
         * 評論用戶
         */
                    @ExcelProperty(value = "評論用戶")
                    private Long userId;
                                /**
         * 評論人名
         */
                    @ExcelProperty(value = "評論人名")
                    private String userName;
                                /**
         * 評論人頭像
         */
                    @ExcelProperty(value = "評論人頭像")
                    private String userHeadUrl;
                                /**
         * 評論內容
         */
                    @ExcelProperty(value = "評論內容")
                    private String content;
                                /**
         * 回復用戶ID
         */
                    @ExcelProperty(value = "回復用戶ID")
                    private Long replyUserId;
                                /**
         * 回復人名
         */
                    @ExcelProperty(value = "回復人名")
                    private String replyUserName;
                                /**
         * 回復人頭像
         */
                    @ExcelProperty(value = "回復人頭像")
                    private String replyUserHeadUrl;
                                /**
         * 點讚數量
         */
                    @ExcelProperty(value = "點讚數量")
                    private Integer praiseNum;
                                /**
         * 回復數量
         */
                    @ExcelProperty(value = "回復數量")
                    private Integer replyNum;
                                /**
         * 評論時間
         */
                    @ExcelProperty(value = "評論時間", converter = LocalDateTimeConverter.class)
                    private LocalDateTime createTime;
    

    }
