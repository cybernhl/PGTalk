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
package org.springblade.im.model.excel;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.write.style.ColumnWidth;
import com.alibaba.excel.annotation.write.style.ContentRowHeight;
import com.alibaba.excel.annotation.write.style.HeadRowHeight;
import lombok.Data;

import java.io.Serializable;

/**
 * 直播機器人對話模板內容实体类
 *
 * @author BladeX
 * @since 2022-06-08
 */
@Data
@ColumnWidth(50)
@HeadRowHeight(80)
@ContentRowHeight(18)
public class RobotTalkTemplateContentExcelVo implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 角色名
	 */
	@ExcelProperty({"說明: \"角色名\"會自動分配，下方填寫的角色名相同時，只表示是該機器人發文不代表直播間看到的名稱。下方角色名可以隨意輸入。不同的名稱代表會由不同的機器人說話。","角色名"})
	private String roleName;

	/**
	 * 内容
	 */
	@ExcelProperty({"說明: 發文的內容","内容"})
	private String content;


}
