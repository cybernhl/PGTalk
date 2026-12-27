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
package org.springblade.im.operation.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.time.LocalDateTime;
import java.io.Serializable;
import java.util.Date;

import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 投诉记录实体类
 *
 * @author BladeX
 * @since 2020-08-20
 */
@Data
@TableName("im_complaint_record")
@ApiModel(value = "ComplaintRecord对象", description = "投诉记录")
public class ComplaintRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;
	/**
	 * 投诉对象id
	 */
	@ApiModelProperty(value = "投诉对象id")
	private Long destId;
	/**
	 * 投诉对象类型 1 个人 2 群聊
	 */
	@ApiModelProperty(value = "投诉对象类型 1 个人 2 群聊 3 直播主播 4. 直播观众 ")
	private Integer destType;
	/**
	 * 图片
	 */
	@ApiModelProperty(value = "图片")
	private String image;
	/**
	 * 描述
	 */
	@ApiModelProperty(value = "描述")
	private String description;
	/**
	 * 投诉类型
	 */
	@ApiModelProperty(value = "投诉类型")
	private Integer type;
	/**
	 * 状态
	 */
	@ApiModelProperty(value = "状态 0 待处理 1 已处理")
	private Integer status;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;
	/**
	 * 創建時間
	 */
	@ApiModelProperty(value = "創建時間")
	@TableField(fill = FieldFill.INSERT)
	private Date createTime;
	/**
	 * 更新時間
	 */
	@ApiModelProperty(value = "更新時間")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private Date updateTime;



}
