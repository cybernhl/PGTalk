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
 * 直播隨機禮物奖品实体类
 *
 * @author BladeX
 * @since 2022-11-07
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class LiveRandomGiftPrizeExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                    /**
         * 主键
         */
                    @ExcelProperty(value = "主键")
                    private Long id;
                                /**
         * 隨機禮物id
         */
                    @ExcelProperty(value = "隨機禮物id")
                    private Long giftId;
                                /**
         * 獎品ID
         */
                    @ExcelProperty(value = "獎品ID")
                    private Long prizeId;
                                /**
         * 数量
         */
                    @ExcelProperty(value = "数量")
                    private Integer amount;
                                /**
         * 保底門檻
         */
                    @ExcelProperty(value = "保底門檻")
                    private Integer threshold;
                                /**
         * 是否大獎 0 否1 是
         */
                    @ExcelProperty(value = "是否大獎 0 否1 是")
                    private Boolean bigPrize;
    

    }
