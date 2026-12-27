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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * TalkMoney活动记录实体类
 *
 * @author BladeX
 * @since 2021-05-07
 */
@Data
@TableName("im_talk_money_activity_record")
@ApiModel(value = "TalkMoneyActivityRecord对象", description = "TalkMoney活动记录")
public class TalkMoneyActivityRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用户ID
	 */
	@ApiModelProperty(value = "用户ID")
	private Long userId;
	/**
	 * 完成条件
	 */
	@ApiModelProperty(value = "完成条件")
	private String completionConditions;
	/**
	 * 活动类型 0 好友通讯 1 Life关注 2 Life发文 3 站内交友 4 消费满额返利
	 */
	@ApiModelProperty(value = "活动类型 0 好友通讯 1 Life关注 2 Life发文 3 站内交友 4 消费满额返利")
	private Integer activityType;
	/**
	 * 活动奖励
	 */
	@ApiModelProperty(value = "活动奖励")
	private BigDecimal activityAward;
	/**
	 * 状态 0 未发放 1 已发放
	 */
	@ApiModelProperty(value = "状态 0 未发放 1 已发放")
	private Integer status;
	/**
	 * 关联ID
	 */
	@ApiModelProperty(value = "关联ID")
	private Long associateId;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private LocalDateTime createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	private LocalDateTime updateTime;


}
