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

import java.math.BigDecimal;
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
 * 商家代理商结算报表明细实体类
 *
 * @author BladeX
 * @since 2021-08-26
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class BusinessAgentWithdrawDetailExcelVo implements Serializable {

private static final long serialVersionUID = 1L;

                                private Long id;
                                /**
         * 商家用户id
         */
                    @ExcelProperty(value = "商家用户id")
                    private Long userId;
                                /**
         * 收益钻石
         */
                    @ExcelProperty(value = "收益钻石")
                    private BigDecimal amount;
                                /**
         * 代理id
         */
                    @ExcelProperty(value = "代理id")
                    private Long agentId;
                                /**
         * 提现id
         */
                    @ExcelProperty(value = "提现id")
                    private Long withdrawId;
                                /**
         * 结算范围
         */
                    @ExcelProperty(value = "结算范围")
                    private String withdrawScope;
    

    }
