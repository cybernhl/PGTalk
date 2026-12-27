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
package org.springblade.im.finance.vo;

import io.swagger.annotations.ApiModelProperty;
import org.springblade.im.finance.entity.Withdraw;
import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.annotations.ApiModel;

/**
 * 提现记录视图实体类
 *
 * @author Tyd
 * @since 2020-03-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "WithdrawVO对象", description = "提现记录")
public class WithdrawVO extends Withdraw {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty("店家id")
	private String businessId;

	@ApiModelProperty("昵称")
	private String nickName;

	@ApiModelProperty("类型")
	private String typeStr;

	@ApiModelProperty("状态")
	private String statusStr;

	@ApiModelProperty(value = "电话")
	private String mobile;

	@ApiModelProperty("扩展数据")
	private String extendDataStr;

	@ApiModelProperty("發票狀態 0 无需生成 1 成功 2 失败 3 未生成")
	private Integer invoiceStatus;

	@ApiModelProperty("發票號碼")
	private String invoiceNo;
}
