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
package org.springblade.im.activity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.activity.entity.PopularizeUser;

import java.math.BigDecimal;

/**
 * 视图实体类
 *
 * @author BladeX
 * @since 2021-06-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "PopularizeUserVO对象", description = "PopularizeUserVO对象")
public class PopularizeUserVO extends PopularizeUser {
	private static final long serialVersionUID = 1L;

	/**
	 *  用戶暱稱
	 */
	@ApiModelProperty(value = "用戶暱稱")
	private String nickName;

	/**
	 * 預期每月最高獎金
	 */
	@ApiModelProperty(value = "預期每月最高獎金")
	private BigDecimal maxReward;

	/**
	 * 本月下線消費總額
	 */
	@ApiModelProperty(value = "本月下線消費總額")
	private BigDecimal totalConsumeMoney;

	/**
	 *  待結算金額
	 */
	@ApiModelProperty(value = "待結算金額")
	private BigDecimal toBeSettledMoney;
}
