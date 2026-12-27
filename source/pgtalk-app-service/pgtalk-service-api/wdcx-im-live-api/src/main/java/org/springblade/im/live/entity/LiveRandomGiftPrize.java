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
package org.springblade.im.live.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 直播隨機禮物奖品实体类
 *
 * @author BladeX
 * @since 2022-11-07
 */
@Data
@TableName("im_live_random_gift_prize")
@ApiModel(value = "LiveRandomGiftPrize对象", description = "直播隨機禮物奖品")
public class LiveRandomGiftPrize implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 隨機禮物id
	 */
	@ApiModelProperty(value = "隨機禮物id")
	private Long giftId;
	/**
	 * 獎品ID
	 */
	@ApiModelProperty(value = "獎品ID")
	private Long prizeId;
	/**
	 * 数量
	 */
	@ApiModelProperty(value = "数量")
	private Integer amount;
	/**
	 * 保底門檻
	 */
	@ApiModelProperty(value = "保底門檻")
	private Integer threshold;
	/**
	 * 是否大獎 0 否1 是
	 */
	@ApiModelProperty(value = "是否大獎 0 否1 是")
	private Integer bigPrize;


}
