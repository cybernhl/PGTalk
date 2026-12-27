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
package org.springblade.im.group.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import java.io.Serializable;
import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

/**
 * 群组成员活跃度统计表实体类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Data
@TableName("im_group_member_statistics")
@ApiModel(value = "GroupMemberStatistics对象", description = "群组成员活跃度统计表")
public class GroupMemberStatistics implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	* 群组成员活跃度统计表
	*/
		@ApiModelProperty(value = "群组成员活跃度统计表")
		@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	@TableField("userId")
	private Long userId;
	/**
	* 群组id
	*/
		@ApiModelProperty(value = "群组id")
		@TableField("groupId")
	private Long groupId;
	@TableField("msgId")
	private String msgId;
	/**
	* 消息类型
	*/
		@ApiModelProperty(value = "消息类型")
		@TableField("msgType")
	private Integer msgType;
	@TableField("createTime")
	private Long createTime;
	/**
	* 日期 20190726
	*/
		@ApiModelProperty(value = "日期 20190726")
		@TableField("dateVal")
	private String dateVal;
	/**
	* 消息体
	*/
		@ApiModelProperty(value = "消息体")
		@TableField("msgBody")
	private String msgBody;


}
