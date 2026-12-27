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
 * 红包记录实体类
 *
 * @author BladeX
 * @since 2020-07-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_redpacket")
@ApiModel(value = "Redpacket对象", description = "红包记录")
public class Redpacket implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	@TableField("userId")
	private Long userId;
	@TableField("redPacketCount")
	private Integer redPacketCount;
	@TableField("redPacketAmount")
	private BigDecimal redPacketAmount;
	@TableField("redPacketContent")
	private String redPacketContent;
	/**
	* 1人对人红包2是群红包
	*/
		@ApiModelProperty(value = "1人对人红包2是群红包")
		@TableField("destType")
	private Integer destType;
	@TableField("destId")
	private Long destId;
	/**
	* 1随机金额2等额3口令(随机) 4 牛牛（随机） 5 扫雷（随机）
	*/
		@ApiModelProperty(value = "1随机金额2等额3口令(随机) 4 牛牛（随机） 5 扫雷（随机）")
		@TableField("redPacketType")
	private Integer redPacketType;
	@TableField("sendTime")
	private Long sendTime;
	@TableField("finishTime")
	private Long finishTime;
	/**
	* 1未领取完2已经领取完3已回收
	*/
		@ApiModelProperty(value = "1未领取完2已经领取完3已回收")
		private Integer status;
	/**
	* 口令红包口令
	*/
		@ApiModelProperty(value = "口令红包口令")
		private String command;
	/**
	* 限制开红包用户id
	*/
		@ApiModelProperty(value = "限制开红包用户id")
		private String limituser;


}
