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

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.common.json.BigDecimalToStringSerialize;
import org.springblade.im.user.entity.ImUser;

import java.math.BigDecimal;

/**
 * 基础用户视图实体类
 *
 * @author Tyd
 * @since 2020-03-16
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "UserVO对象", description = "基础用户")
public class ImUserVO extends ImUser {
	private static final long serialVersionUID = 1L;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "餘額")
	private BigDecimal money;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "直播餘額")
	private BigDecimal liveMoney;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "商家餘額")
	private BigDecimal merchantMoney;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "钻石")
	private BigDecimal diamond;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "直播收入钻石")
	private BigDecimal liveDiamond;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "声聊收入钻石")
	private BigDecimal voiceDiamond;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "PT余额")
	private BigDecimal ptMoney;

	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	@ApiModelProperty(value = "消費總額")
	private BigDecimal consumptionMoney;

	@ApiModelProperty(value = "一代推薦人數")
	private Integer recommendedNumber;

	@ApiModelProperty(value = "1接收提示0不接收提示")
	private Integer receiveTip;

	@ApiModelProperty(value = "群組")
	private String group;
}
