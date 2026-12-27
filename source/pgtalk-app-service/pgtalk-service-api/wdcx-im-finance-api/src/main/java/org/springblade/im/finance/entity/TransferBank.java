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
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 汇款银行卡管理实体类
 *
 * @author BladeX
 * @since 2021-01-28
 */
@Data
@TableName("im_transfer_bank")
@ApiModel(value = "TransferBank对象", description = "汇款银行卡管理")
public class TransferBank implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 银行卡号
	 */
	@ApiModelProperty(value = "银行卡号")
	private String cardNo;
	/**
	 * 银行名称
	 */
	@ApiModelProperty(value = "银行名称")
	private String bankName;
	/**
	 * 户名
	 */
	@ApiModelProperty(value = "户名")
	private String account;
	/**
	 * 开户行名称
	 */
	@ApiModelProperty(value = "开户行名称")
	private String bankBranchName;
	/**
	 * 银行卡图片
	 */
	@ApiModelProperty(value = "银行卡图片")
	private String bankUrl;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;
	/**
	 * 状态 0 未启用 1 启用
	 */
	@ApiModelProperty(value = "状态 0 未启用 1 启用")
	private Integer status;
	/**
	 * 排序
	 */
	@ApiModelProperty(value = "排序")
	private Integer sort;
	/**
	 * 账号类型 0 实体账号 1 虚拟账号 2 移动支付
	 */
	@ApiModelProperty(value = "账号类型 0 实体账号 1 虚拟账号 2 移动支付")
	private Integer accountType;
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
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;

	/**
	 * 是否需要实名认证 0 否 1 是
	 */
	private Integer realAuth;

	/**
	 * 企业代码
	 */
	@ApiModelProperty(value = "企业代码")
	private String enterpriseCode;

	/**
	 * 单笔汇款上限
	 */
	@ApiModelProperty(value = "单笔汇款上限")
	private BigDecimal remittanceLimit;

	/**
	 * 每月汇款上限
	 */
	@ApiModelProperty(value = "每月汇款上限")
	private BigDecimal monthRemittanceLimit;

	/**
	 * 汇款限制
	 */
	@ApiModelProperty(value = "汇款说明")
	private String remittanceDesc;

	/**
	 * 提醒描述
	 */
	@ApiModelProperty(value = "提醒描述")
	private String remindDesc;

	@ApiModelProperty(value = "银行卡类型")
	private Integer bankType;
}
