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
package org.springblade.im.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 簡訊記錄实体类
 *
 * @author BladeX
 * @since 2021-09-24
 */
@Data
@TableName("im_register_activity_sms_records")
@ApiModel(value = "RegisterActivitySmsRecords对象", description = " 簡訊記錄")
public class RegisterActivitySmsRecords implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 名稱
	 */
	@ApiModelProperty(value = "名稱")
	private String name;
	/**
	 * 發送時間
	 */
	@ApiModelProperty(value = "發送時間")
	@TableField(fill = FieldFill.INSERT)
	private LocalDateTime createTime;
	/**
	 * 發送內容
	 */
	@ApiModelProperty(value = "發送內容")
	private String content;
	/**
	 * 發送總數
	 */
	@ApiModelProperty(value = "發送總數")
	private Integer sendCount;
	/**
	 * 發送人
	 */
	@TableField(fill = FieldFill.INSERT)
	@ApiModelProperty(value = "發送人")
	private String operator;


}
