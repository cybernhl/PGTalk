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
package org.springblade.im.third.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.third.entity.UserPayOrders;

/**
 * 用户支付订单表视图实体类
 *
 * @author BladeX
 * @since 2020-09-01
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "UserPayOrdersVO对象", description = "用户支付订单表")
public class UserPayOrdersVO extends UserPayOrders {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty("商户名称")
	private String name;

	@ApiModelProperty("擴展字段")
	private String extendData;

}
