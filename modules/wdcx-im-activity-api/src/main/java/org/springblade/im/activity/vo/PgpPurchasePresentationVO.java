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
import org.springblade.im.activity.entity.ActivityTime;
import org.springblade.im.activity.entity.PgpPurchasePresentation;
import org.springblade.im.activity.entity.PgpPurchasePresentationCondition;

import java.util.List;

/**
 * Pgp活动视图实体类
 *
 * @author BladeX
 * @since 2021-09-02
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "PgpPurchasePresentation对象", description = "Pgp活动")
public class PgpPurchasePresentationVO extends PgpPurchasePresentation {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty("參與人數")
	private Integer participate;

	@ApiModelProperty("贈送PGP總數")
	private Integer pgpTotal;

	@ApiModelProperty("贈送PT總數")
	private Integer ptTotal;

	@ApiModelProperty("購點滿贈")
	private List<PgpPurchasePresentationCondition> presentationConditionList;
}
