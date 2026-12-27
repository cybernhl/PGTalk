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
package org.springblade.im.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 持币返利记录表实体类
 *
 * @author BladeX
 * @since 2020-06-12
 */
@Data
@TableName("im_holding_currency_cash_back_record")
@ApiModel(value = "HoldingCurrencyCashBackRecord对象", description = "持币返利记录表")
public class HoldingCurrencyCashBackRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;
	/**
	 * 持币数量
	 */
	@ApiModelProperty(value = "持币数量")
	private BigDecimal holdingAmount;
	/**
	 * 返利数量
	 */
	@ApiModelProperty(value = "返利数量")
	private BigDecimal cashBackAmount;
	/**
	 * 返利比例
	 */
	@ApiModelProperty(value = "返利比例")
	private BigDecimal cashBackScale;
	/**
	 * 关联id
	 */
	@ApiModelProperty(value = "关联id")
	private String associateId;
	/**
	 * 状态
	 */
	@ApiModelProperty(value = "状态")
	private Integer status;
	/**
	 * 完成时间
	 */
	@ApiModelProperty(value = "完成时间")
	private Date completeTime;
	/**
	 * 創建時間
	 */
	@ApiModelProperty(value = "創建時間")
	@TableField(fill = FieldFill.INSERT)
	private Date createTime;
	/**
	 * 更新時間
	 */
	@ApiModelProperty(value = "更新時間")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private Date updateTime;

}
