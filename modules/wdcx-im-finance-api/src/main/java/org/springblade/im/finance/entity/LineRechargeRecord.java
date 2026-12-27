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

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * ATM線下充值实体类
 *
 * @author BladeX
 * @since 2020-04-12
 */
@Data
@TableName(value = "im_line_recharge_record", autoResultMap =true)
@ApiModel(value = "lineRechargeRecord对象", description = "ATM線下充值管理")
public class LineRechargeRecord implements Serializable {

	/**
	 *
	 */
	private static final long serialVersionUID = -5979491239245649945L;
	/**
	 * id
	 */
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;

	/**
	 * 收款信息
	 */
	@ApiModelProperty(value = "收款信息", example = "{ \"account\": \"1111111111\", \"bankBranch\": \"支行\", \"bankName\": \"中国银行\", \"payee\": \"SS\" }")
	@TableField(value = "receive_account", typeHandler = FastjsonTypeHandler.class)
	private ExtendData receiveAccount;

	@ApiModelProperty("银行名称")
	private String bankName;

	@ApiModelProperty("账户")
	private String account;

	@ApiModelProperty("匯款人")
	private String payee;

	/**
	 * 状态 0 審核中 1 審核成功 2 審核失敗
	 */
	@ApiModelProperty(value = "状态")
	private Integer status;

	/**
	 * 金額
	 */
	@ApiModelProperty(value = "金額")
	protected BigDecimal money;

	/**
	 * 实际金額
	 */
	@ApiModelProperty(value = "实际金額")
	protected BigDecimal realMoney;

	/**
	 * 加點數量
	 */
	@ApiModelProperty(value = "加點數量")
	protected BigDecimal amount;

	/**
	 * 贈送加點數量
	 */
	@ApiModelProperty(value = "贈送加點數量")
	private BigDecimal giveAmount;

	/**
	 * 总加點數量
	 */
	@ApiModelProperty(value = "总加點數量")
	private BigDecimal totalAmount;

	@ApiModelProperty(value = "赠送类型 0 不赠送 1 赠送")
	private Integer giveFlag;

	@ApiModelProperty(value = "赠送模型 0 按比例 1 按数量")
	private Integer giveModel;

	@ApiModelProperty(value = "赠送比例 或 数量 ")
	private BigDecimal giveNum;

	/**
	 * 審核用戶id
	 */
	@ApiModelProperty(value = "審核用戶id")
	private Long auditId;

	/**
	 * 審核用戶名稱
	 */
	@ApiModelProperty(value = "審核用戶名稱")
	private String auditName;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@TableField(fill = FieldFill.INSERT)
	private Long createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private Long updateTime;

	@ApiModelProperty(value = "备注")
	private String remark;

	@ApiModelProperty(value = "币种")
	private String currency;

	/**
	 * 虚拟账号
	 */
	@ApiModelProperty(value = "虚拟账号")
	private String flowNo;

	/**
	 * 汇款账号
	 */
	@ApiModelProperty(value = "汇款账号")
	private String remittanceAccount;

	/**
	 * 汇款时间
	 */
	@ApiModelProperty(value = "汇款时间")
	private String remittanceTime;

	/**
	 * 汇款状态 0 未汇款 1 已汇款
	 */
	@ApiModelProperty(value = "汇款状态 0 未汇款 1 已汇款 2 退款")
	private Integer payStatus;

	/**
	 * 汇款类型
	 */
	@ApiModelProperty(value = "汇款类型")
	private String remittanceType;

	/**
	 * 票据
	 */
	@ApiModelProperty(value = "票据")
	private String bill;

	/**
	 * 汇款银行Id
	 */
	private Long bankId;

	/**
	 * 回调信息
	 */
	private String callbackMessage;

	/**
	 * 退款订单号
	 */
	private String refundTransactionId;

	/**
	 * 退款时间
	 */
	private Date refundTransactionTime;
}
