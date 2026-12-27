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
 * 直播声聊代理商提现明细实体类
 *
 * @author BladeX
 * @since 2021-06-28
 */
@Data
@TableName("im_live_agent_withdraw_detail")
@ApiModel(value = "LiveAgentWithdrawDetail对象", description = "直播声聊代理商提现明细")
public class LiveAgentWithdrawDetail implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 主播id
	 */
	@ApiModelProperty(value = "主播id")
	private Long userId;
	/**
	 * 收益钻石
	 */
	@ApiModelProperty(value = "收益钻石")
	private BigDecimal amount;
	/**
	 * 代理id
	 */
	@ApiModelProperty(value = "代理id")
	private Long agentId;
	/**
	 * 提现id
	 */
	@ApiModelProperty(value = "提现id")
	private String withdrawId;
	/**
	 * 提现类型 0 直播 1 声聊
	 */
	@ApiModelProperty(value = "提现类型 0 直播 1 声聊")
	private Integer withdrawType;
	/**
	 * 结算范围
	 */
	@ApiModelProperty(value = "结算范围")
	private String withdrawScope;


}
