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

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 直播鉴黄实体类
 *
 * @author BladeX
 * @since 2021-05-19
 */
@Data
@TableName("im_live_detect_yellow_record")
@ApiModel(value = "LiveDetectYellowRecord对象", description = "LiveDetectYellowRecord对象")
public class LiveDetectYellowRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 回调通知ID
	 */
	@ApiModelProperty(value = "回调通知ID")
	private String requestId;
	/**
	 * 主播
	 */
	@ApiModelProperty(value = "主播")
	private Long anchorId;
	/**
	 * 截图
	 */
	@ApiModelProperty(value = "截图")
	private String screenshot;
	/**
	 * 建议
	 */
	@ApiModelProperty(value = "建议")
	private String suggestion;
	/**
	 * 状态 0 待处理 1 不予处理 2 禁播
	 */
	@ApiModelProperty(value = "状态 0 待处理 1 不予处理 2 禁播")
	private Integer status;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;
	/**
	 * 直播记录id
	 */
	@ApiModelProperty(value = "直播记录id")
	private Long recordId;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private String operator;
	/**
	 * MD5加密值
	 */
	@ApiModelProperty(value = "MD5加密值")
	private String checkSum;
	/**
	 * 审核结果
	 */
	@ApiModelProperty(value = "审核结果")
	private String scene;
	/**
	 * 回调信息
	 */
	@ApiModelProperty(value = "回调信息")
	private String callbackMessage;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@TableField(fill = FieldFill.INSERT)
	private LocalDateTime createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private LocalDateTime updateTime;


}
