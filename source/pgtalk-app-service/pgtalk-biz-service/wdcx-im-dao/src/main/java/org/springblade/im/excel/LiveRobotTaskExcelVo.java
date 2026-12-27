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
 * 直播機器人任務实体类
 *
 * @author BladeX
 * @since 2022-04-24
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class LiveRobotTaskExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                    /**
         * 主鍵
         */
                    @ExcelProperty(value = "主鍵")
                    private Long id;
                                /**
         * 主播
         */
                    @ExcelProperty(value = "主播")
                    private String anchorId;
                                /**
         * 機器人數量
         */
                    @ExcelProperty(value = "機器人數量")
                    private Integer robotNum;
                                /**
         * 任務開始時間
         */
                    @ExcelProperty(value = "任務開始時間")
                    private Integer taskDelay;
                                /**
         * 任務規則
         */
                    @ExcelProperty(value = "任務規則")
                    private String taskRule;
                                /**
         * 狀態 0 禁用 1 啟用
         */
                    @ExcelProperty(value = "狀態 0 禁用 1 啟用")
                    private Boolean status;
                                /**
         * 操作人
         */
                    @ExcelProperty(value = "操作人")
                    private String operator;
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
