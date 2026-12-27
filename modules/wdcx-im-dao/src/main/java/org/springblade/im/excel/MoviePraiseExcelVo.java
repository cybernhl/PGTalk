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
import java.io.Serializable;

import lombok.Data;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import com.alibaba.excel.converters.date.DateStringConverter;
import org.springblade.im.excel.converters.LocalDateTimeConverter;

/**
 * 影片点赞实体类
 *
 * @author BladeX
 * @since 2022-10-27
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class MoviePraiseExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                    /**
         * 主鍵
         */
                    @ExcelProperty(value = "主鍵")
                    private Long id;
                                /**
         * 影片ID
         */
                    @ExcelProperty(value = "影片ID")
                    private Long movieId;
                                /**
         * 評論ID
         */
                    @ExcelProperty(value = "評論ID")
                    private Long commentId;
                                /**
         * 用戶ID
         */
                    @ExcelProperty(value = "用戶ID")
                    private Long userId;
                                /**
         * 用戶名
         */
                    @ExcelProperty(value = "用戶名")
                    private String userName;
                                /**
         * 用戶頭像
         */
                    @ExcelProperty(value = "用戶頭像")
                    private String userHeadUrl;
                                /**
         * 點讚時間
         */
                    @ExcelProperty(value = "點讚時間")
                    private Long createTime;
                                /**
         * 点赞类型 0 点赞影片 1 点赞评论
         */
                    @ExcelProperty(value = "点赞类型 0 点赞影片 1 点赞评论")
                    private Integer praiseType;
    

    }
