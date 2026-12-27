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
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 领红包记录实体类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_redpacket_history")
@ApiModel(value = "RedpacketHistory对象", description = "领红包记录")
public class RedpacketHistory implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	@TableField("redPacketId")
	private Long redPacketId;
	@TableField("userId")
	private Long userId;
	private BigDecimal amount;
	@TableField("createTime")
	private Long createTime;
	/**
	* 牛牛点数
	*/
		@ApiModelProperty(value = "牛牛点数")
		private Integer niuniu;
	/**
	* 是否中雷 0 否 1 是
	*/
		@ApiModelProperty(value = "是否中雷 0 否 1 是")
		private Integer boom;
	/**
	* 是否是庄家
	*/
		@ApiModelProperty(value = "是否是庄家")
		private Integer master;
	/**
	* 冻结金额
	*/
		@ApiModelProperty(value = "冻结金额")
		@TableField("frozenAmount")
	private BigDecimal frozenAmount;
	/**
	* 盈亏金额
	*/
		@ApiModelProperty(value = "盈亏金额")
		@TableField("tansAmount")
	private BigDecimal tansAmount;
	/**
	* 牛牛 结果  -1 庄赢 0 平局  1 闲赢
	*/
		@ApiModelProperty(value = "牛牛 结果  -1 庄赢 0 平局  1 闲赢")
		@TableField("compareRes")
	private Integer compareRes;

	/**
	 * 关联id
	 */
	private Long associateId;


}
