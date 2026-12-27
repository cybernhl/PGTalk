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
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 直播声聊代理商提现实体类
 *
 * @author BladeX
 * @since 2021-06-24
 */
@Data
@TableName("im_live_agent_withdraw")
@ApiModel(value = "LiveAgentWithdraw对象", description = "直播声聊代理商提现")
public class LiveAgentWithdraw implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;
	/**
	 * 扩展数据
	 */
	@ApiModelProperty(value = "扩展数据")
	private String extendData;
	/**
	 * 提现金额
	 */
	@ApiModelProperty(value = "提现金额")
	private BigDecimal amount;
	/**
	 * 实际提现金额
	 */
	@ApiModelProperty(value = "实际提现金额")
	private BigDecimal realAmount;
	/**
	 * 手续费
	 */
	@ApiModelProperty(value = "手续费")
	private BigDecimal handlingFee;
	/**
	 * 结账方式 0 转到PGP 1 转到银行卡
	 */
	@ApiModelProperty(value = "结账方式 0 转到PGP 1 转到银行卡")
	private Integer payType;
	/**
	 * 完成时间
	 */
	@ApiModelProperty(value = "完成时间")
	private LocalDateTime completeTime;

	/**
	 * 状态
	 */
	@ApiModelProperty(value = "状态")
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
	@TableField(fill = FieldFill.INSERT)
	private LocalDateTime createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private LocalDateTime updateTime;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private String operator;
	/**
	 * 审核时间
	 */
	@ApiModelProperty(value = "审核时间")
	private LocalDateTime reviewTime;
	/**
	 * 提现类型 0 直播 1 声聊
	 */
	@ApiModelProperty(value = "提现类型 0 直播 1 声聊")
	private Integer withdrawType;
	/**
	 * 结算类型 1 每周 2 每半月 3 每月
	 */
	@ApiModelProperty(value = "结算类型 1 每周 2 每半月 3 每月")
	private Integer checkoutPeriod;
	/**
	 * 比值
	 */
	@ApiModelProperty(value = "比值")
	private BigDecimal exchangeRate;
	/**
	 * 结算范围
	 */
	@ApiModelProperty(value = "结算范围")
	private String withdrawScope;

	@ApiModelProperty(value = "保底金额")
	private BigDecimal guaranteedAmount;

	@ApiModelProperty(value = "提现金额")
	private BigDecimal withdrawAmount;

}
