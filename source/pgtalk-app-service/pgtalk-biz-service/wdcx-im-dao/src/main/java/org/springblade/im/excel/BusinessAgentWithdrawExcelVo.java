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
 * 商家代理商结算报表实体类
 *
 * @author BladeX
 * @since 2021-08-26
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class BusinessAgentWithdrawExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	private Long id;
	/**
	 * 用户id
	 */
	@ExcelProperty(value = "用戶id")
	private Long userId;

	/**
	 * 收款銀行
	 */
	@ExcelProperty("收款銀行")
	private String bankName;

	/**
	 * 分行名稱
	 */
	@ExcelProperty("分行名稱")
	private String bankBranch;

	/**
	 * 銀行賬戶
	 */
	@ExcelProperty("銀行賬戶")
	private String account;

	/**
	 * 收款人
	 */
	@ExcelProperty("收款人")
	private String payee;

	/**
	 * 扩展数据
	 */
	private String extendData;
	/**
	 * 提现金额
	 */
	@ExcelProperty(value = "提現金額")
	private BigDecimal amount;
	/**
	 * 实际提现金额
	 */
	@ExcelProperty(value = "實際提現金額")
	private BigDecimal realAmount;
	/**
	 * 手续费
	 */
	@ExcelProperty(value = "手續費")
	private BigDecimal handlingFee;
	/**
	 * 结账方式 0 转到PGP 1 转到银行卡
	 */
	@ExcelProperty(value = "結賬方式")
	private String payType;
	/**
	 * 完成时间
	 */
	@ExcelProperty(value = "完成時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime completeTime;
	/**
	 * 状态
	 */
	@ExcelProperty(value = "狀態")
	private String status;
	/**
	 * 备注
	 */
	@ExcelProperty(value = "備註")
	private String remark;
	/**
	 * 创建时间
	 */
	@ExcelProperty(value = "創建時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime createTime;
	/**
	 * 更新时间
	 */
	@ExcelProperty(value = "更新時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime updateTime;
	/**
	 * 操作人
	 */
	@ExcelProperty(value = "操作人")
	private String operator;
	/**
	 * 审核时间
	 */
	@ExcelProperty(value = "審核時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime reviewTime;
	/**
	 * 结算类型 1 每周 2 每半月 3 每月
	 */
	@ExcelProperty(value = "結算類型")
	private String checkoutPeriod;
	/**
	 * 结算范围
	 */
	@ExcelProperty(value = "結算範圍")
	private String withdrawScope;



}
