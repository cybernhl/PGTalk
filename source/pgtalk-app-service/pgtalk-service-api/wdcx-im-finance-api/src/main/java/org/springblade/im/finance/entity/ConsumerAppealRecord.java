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
package org.springblade.im.finance.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 消费申诉记录实体类
 *
 * @author BladeX
 * @since 2020-11-19
 */
@Data
@TableName("im_consumer_appeal_record")
@ApiModel(value = "ConsumerAppealRecord对象", description = "消费申诉记录")
public class ConsumerAppealRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;
	/**
	 * 店家名字
	 */
	@ApiModelProperty(value = "店家名字")
	private String businessName;
	/**
	 * 联系号码
	 */
	@ApiModelProperty(value = "联系号码")
	private String contactNumber;
	/**
	 * 联系方式 1 电话 2 邮箱
	 */
	@ApiModelProperty(value = "联系方式 1 电话 2 邮箱")
	private Integer contactType;
	/**
	 * 描述
	 */
	@ApiModelProperty(value = "描述")
	private String description;
	/**
	 * 申诉类型
	 */
	@ApiModelProperty(value = "申诉类型 1 购买点数 2 店家点数")
	private Integer appealType;
	/**
	 * 状态
	 */
	@ApiModelProperty(value = "状态 0 待处理 1 处理中 2 处理完成")
	private Integer status;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private Date createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	private Date updateTime;
	/**
	 * 处理人
	 */
	@ApiModelProperty(value = "处理人")
	private String operator;
	/**
	 * 处理时间
	 */
	@ApiModelProperty(value = "处理时间")
	private Date completeTime;


}
