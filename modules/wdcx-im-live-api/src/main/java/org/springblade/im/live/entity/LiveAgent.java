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

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 代理商实体类
 *
 * @author BladeX
 * @since 2021-06-22
 */
@Data
@TableName("im_live_agent")
@ApiModel(value = "LiveAgent对象", description = "代理商")
public class LiveAgent implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	private Long id;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	@NotNull(message = "用戶ID不能為空")
	private Long userId;
	/**
	 * 代理商类型 0 直播 1 声聊
	 */
	@ApiModelProperty(value = "代理商类型 0 直播 1 声聊 2 商家")
	@NotNull(message = "代理商類型不能為空")
	private Integer agentType;
	/**
	 * 联系电话
	 */
	@ApiModelProperty(value = "联系电话")
	private String contactNumber;
	/**
	 * 邮箱
	 */
	@ApiModelProperty(value = "邮箱")
	private String email;
	/**
	 * 结算类型 1 每周 2 每半月 3 每月
	 */
	@ApiModelProperty(value = "结算类型 1 每周 2 每半月 3 每月")
	private Integer checkoutPeriod;
	/**
	 * 平台佣金
	 */
	@ApiModelProperty(value = "平台佣金")
	private BigDecimal platformCommission;
	/**
	 * 收款银行
	 */
	@ApiModelProperty(value = "收款银行")
	private String bankName;
	/**
	 * 分行名称
	 */
	@ApiModelProperty(value = "分行名称")
	private String bankBranchName;
	/**
	 * 收款人
	 */
	@ApiModelProperty(value = "收款人")
	private String payee;
	/**
	 * 银行卡号
	 */
	@ApiModelProperty(value = "银行卡号")
	private String account;
	/**
	 * 状态 0 停用 1 启用
	 */
	@ApiModelProperty(value = "状态 0 停用 1 启用")
	private Integer status;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@TableField(fill = FieldFill.INSERT)
	private LocalDateTime createTime;
	/**
	 * 更新时间
	 */
	@TableField(fill = FieldFill.INSERT_UPDATE)
	@ApiModelProperty(value = "更新时间")
	private LocalDateTime updateTime;
	/**
	 * 操作人
	 */
	@TableField(fill = FieldFill.INSERT_UPDATE)
	@ApiModelProperty(value = "操作人")
	private String operator;

	/**
	 * 连锁店数量
	 */
	@ApiModelProperty(value = "连锁店数量")
	private Integer storesCount;


}
