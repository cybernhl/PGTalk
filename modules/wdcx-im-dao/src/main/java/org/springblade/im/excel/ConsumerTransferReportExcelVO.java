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
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 消费转账记录视图实体类
 *
 * @author BladeX
 * @since 2021-03-22
 */
@Data
@ApiModel(value = "ConsumerTransferReportExcelVO对象", description = " 商家營業額報表")
public class ConsumerTransferReportExcelVO {
	private static final long serialVersionUID = 1L;

	@ExcelProperty("店家ID")
	private Long id;

	@ExcelProperty("用戶ID")
	private Long userId;

	@ExcelProperty("店家名稱")
	private String nickName;

	@ExcelProperty("交易开始時間")
	private String begTime;

	@ExcelProperty("交易结束時間")
	private String endTime;

	@ExcelProperty("總交易金額（PGP）")
	private BigDecimal totalMoney;

	@ExcelProperty("地区")
	private String country;

	@ExcelProperty("省份")
	private String province;

	@ExcelProperty("区县")
	private String city;

}
