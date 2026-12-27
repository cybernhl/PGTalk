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
 * 直播機器人任務实体类
 *
 * @author BladeX
 * @since 2022-04-24
 */
@Data
@TableName("im_live_robot_task")
@ApiModel(value = "LiveRobotTask对象", description = "直播機器人任務")
public class LiveRobotTask implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 任務名
	 */
	@ApiModelProperty(value = "任務名")
	private String taskName;
	/**
	 * 主播
	 */
	@ApiModelProperty(value = "主播")
	private String anchorId;
	/**
	 * 機器人數量
	 */
	@ApiModelProperty(value = "機器人數量")
	private Integer robotNum;
	/**
	 * 任務開始時間
	 */
	@ApiModelProperty(value = "任務開始時間")
	private Integer taskDelay;
	/**
	 * 任務規則
	 */
	@ApiModelProperty(value = "任務規則", example = "[{\"content\": \"進入直播間\", \"maxTime\": 60, \"minTime\": 30, \"messageType\": 0}, {\"content\": \"已按讚\", \"maxTime\": 10, \"minTime\": 5, \"messageType\": 2}, {\"content\": \"你好啊,主播\", \"maxTime\": 10, \"minTime\": 5, \"messageType\": 3}, {\"content\": \"離開直播間\", \"maxTime\": 60, \"minTime\": 30, \"messageType\": 1}]")
	private String taskRule;
	/**
	 * 狀態 0 禁用 1 啟用
	 */
	@ApiModelProperty(value = "狀態 0 禁用 1 啟用")
	private Integer status;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private String operator;
	/**
	 * 創建時間
	 */
	@ApiModelProperty(value = "創建時間")
	@TableField(fill = FieldFill.INSERT)
	private LocalDateTime createTime;
	/**
	 * 更新時間
	 */
	@ApiModelProperty(value = "更新時間")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private LocalDateTime updateTime;


}
