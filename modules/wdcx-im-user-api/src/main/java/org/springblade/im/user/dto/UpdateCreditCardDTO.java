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
package org.springblade.im.user.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 信用卡数据传输对象实体类
 *
 * @author BladeX
 * @since 2021-09-11
 */
@Data
public class UpdateCreditCardDTO implements Serializable {


	@ApiModelProperty(value = "ID")
	private Long id;

	/**
	 * 名称
	 */
	@NotBlank(message = "名稱不能為空")
	@ApiModelProperty(value = "名称")
	private String cardName;
	/**
	 * 支付密码
	 */
	@ApiModelProperty(value = "支付密码")
	private String payPwd;
	/**
	 * 有效年份
	 */
	@NotBlank(message = "有效年份不能為空")
	@ApiModelProperty(value = "有效年份")
	private String year;
	/**
	 * 有效月份
	 */
	@NotBlank(message = "有效月份不能為空")
	@ApiModelProperty(value = "有效月份")
	private String month;
	/**
	 * 安全码
	 */
	@NotBlank(message = "安全码不能為空")
	@ApiModelProperty(value = "安全码")
	private String securityCode;

	@ApiModelProperty(value = "排序")
	private Integer sort;

}
