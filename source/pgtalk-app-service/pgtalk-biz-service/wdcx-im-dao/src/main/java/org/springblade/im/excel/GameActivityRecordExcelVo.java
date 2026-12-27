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
 * 遊戲活动抽奖记录实体类
 *
 * @author BladeX
 * @since 2022-11-01
 */
@Data
@ColumnWidth(25)
@HeadRowHeight(20)
@ContentRowHeight(18)
public class GameActivityRecordExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;


	@ExcelProperty(value = "用戶ID")
	private Long userId;

	@ExcelProperty(value = "遊戲ID")
	private Long gameId;

	@ExcelProperty(value = "遊戲名稱")
	private String activityName;

	@ExcelProperty(value = "遊戲分數")
	private Integer score;

	@ExcelProperty(value = "遊戲時長")
	private Integer gameTime;

	@ExcelProperty(value = "獎品類型")
	private String currencyType;

	@ExcelProperty(value = "獲贈獎品名")
	private String prizeName;

	@ExcelProperty(value = "獲贈獎品")
	private String amount;

	@ExcelProperty(value = "獎品發放時間", converter = LocalDateTimeConverter.class)
	private LocalDateTime createTime;


}
