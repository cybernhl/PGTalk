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
package org.springblade.im.activity.dto;

import io.swagger.annotations.ApiModelProperty;
import org.springblade.im.activity.entity.ActivityRecord;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;

/**
 * 活动抽奖记录数据传输对象实体类
 *
 * @author BladeX
 * @since 2020-04-27
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class ActivityRecordDTO extends ActivityRecord {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty("開獎標題")
	private String title;

	@ApiModelProperty("昵稱")
	private String nickName;

	@ApiModelProperty("手机号")
	private String mobile;

	@ApiModelProperty("开始时间")
	private Date startTime;

	@ApiModelProperty("结束时间")
	private Date endTime;

}
