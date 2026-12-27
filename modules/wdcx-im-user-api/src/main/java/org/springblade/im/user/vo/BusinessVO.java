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
package org.springblade.im.user.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.user.entity.Business;
import org.springblade.im.user.entity.BusinessInvoice;
import org.springblade.im.user.entity.BusinessPayment;

/**
 * 商家表视图实体类
 *
 * @author Tyd
 * @since 2020-03-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "BusinessVO对象", description = "商家表")
public class BusinessVO extends Business {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty("手机号")
	private String mobile;

	@ApiModelProperty("昵称")
	private String nickName;

	@ApiModelProperty("类型")
	private String typeStr;

	@ApiModelProperty("状态")
	private String statusStr;

	@ApiModelProperty("扩展数据")
	private String extendDataStr;

	@ApiModelProperty("邮箱")
	private String mail;

	@ApiModelProperty("银行卡提款方式")
	private BusinessPayment bankPayment;

	@ApiModelProperty("金砖提款方式")
	private BusinessPayment jzPayment;

	@ApiModelProperty("富比世提款方式")
	private BusinessPayment fbsPayment;

	@ApiModelProperty("開票信息")
	private BusinessInvoice businessInvoice;
}
