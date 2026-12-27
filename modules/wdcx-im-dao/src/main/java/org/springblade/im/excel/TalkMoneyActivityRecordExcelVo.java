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
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * TalkMoney活动条件实体类
 *
 * @author BladeX
 * @since 2021-07-20
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class TalkMoneyActivityRecordExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ExcelProperty(value = "獎勵編號")
	private Long id;
	/**
	 * 用户ID
	 */
	@ExcelProperty(value = "用戶ID")
	private Long userId;
	/**
	 * 活动奖励
	 */
	@ExcelProperty(value = "獎勵點數")
	private BigDecimal activityAward;
	/**
	 * 活动类型 0 好友通讯 1 Life关注 2 Life发文 3 站内交友 4 消费满额返利
	 */
	@ExcelProperty(value = "獎勵類型")
	private String activityType;
	/**
	 * 创建时间
	 */
	@ExcelProperty(value = "獲得獎勵時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime createTime;
	/**
	 * 完成条件
	 */
	@ExcelProperty(value = "備註")
	private String completionConditions;


}
