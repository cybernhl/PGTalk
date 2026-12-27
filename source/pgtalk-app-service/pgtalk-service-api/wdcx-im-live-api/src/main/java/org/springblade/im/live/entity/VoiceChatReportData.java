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
package org.springblade.im.live.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 实体类
 *
 * @author BladeX
 * @since 2021-07-15
 */
@Data
@TableName("im_voice_chat_report_data")
@ApiModel(value = "VoiceChatReportData对象", description = "VoiceChatReportData对象")
public class VoiceChatReportData implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用户Id
	 */
	@ApiModelProperty(value = "用户Id")
	private Long userId;
	/**
	 * 總營收
	 */
	@ApiModelProperty(value = "總營收")
	private BigDecimal totalIncome;
	/**
	 * 接通數
	 */
	@ApiModelProperty(value = " 接通數")
	private Integer connectCount;
	/**
	 * 未接通數
	 */
	@ApiModelProperty(value = "訂單總數")
	private Integer totalCount;
	/**
	 * 追蹤數
	 */
	@ApiModelProperty(value = "追蹤數")
	private Integer fansCount;
	/**
	 * 瀏覽數
	 */
	@ApiModelProperty(value = "瀏覽數")
	private Integer viewingCount;

	@ApiModelProperty(value = "创建时间")
	private LocalDateTime createTime;


}
