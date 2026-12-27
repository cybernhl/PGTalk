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
 * 直播機器人對話模板实体类
 *
 * @author BladeX
 * @since 2022-06-08
 */
@Data
@TableName("im_live_robot_talk_template")
@ApiModel(value = "LiveRobotTalkTemplate对象", description = "直播機器人對話模板")
public class LiveRobotTalkTemplate implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 模板ID
	 */
	@ApiModelProperty(value = "模板ID")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 標題
	 */
	@ApiModelProperty(value = "標題")
	private String title;
	/**
	 * 角色數量
	 */
	@ApiModelProperty(value = "角色數量")
	private Integer roleNum;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private String operator;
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
