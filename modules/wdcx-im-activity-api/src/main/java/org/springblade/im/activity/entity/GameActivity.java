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
 * 遊戲活动实体类
 *
 * @author BladeX
 * @since 2022-11-02
 */
@Data
@TableName("im_game_activity")
@ApiModel(value = "GameActivity对象", description = "遊戲活动")
public class GameActivity implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 标题
	 */
	@ApiModelProperty(value = "标题")
	private String title;
	/**
	 * 封面
	 */
	@ApiModelProperty(value = "封面")
	private String cover;
	/**
	 * 遊戲次數
	 */
	@ApiModelProperty(value = "遊戲次數")
	private Integer gameCount;
	/**
	 * 遊戲地址
	 */
	@ApiModelProperty(value = "遊戲地址")
	private String gameUrl;
	/**
	 * 开始时间
	 */
	@ApiModelProperty(value = "开始时间")
	private LocalDateTime startTime;
	/**
	 * 结束时间
	 */
	@ApiModelProperty(value = "结束时间")
	private LocalDateTime endTime;
	/**
	 * 獎品規則
	 */
	@ApiModelProperty(value = "獎品規則")
	private String prizeRule;
	/**
	 * 狀態 0 禁用 1 啟用
	 */
	@ApiModelProperty(value = "狀態 0 禁用 1 啟用")
	private Integer status;
	/**
	 * 排序
	 */
	@ApiModelProperty(value = "排序")
	private Integer sort;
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
