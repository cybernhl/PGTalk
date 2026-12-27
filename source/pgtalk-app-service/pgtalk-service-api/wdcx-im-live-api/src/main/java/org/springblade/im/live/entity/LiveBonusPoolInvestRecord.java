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
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 獎金池投入記錄实体类
 *
 * @author BladeX
 * @since 2022-11-14
 */
@Data
@TableName("im_live_bonus_pool_invest_record")
@ApiModel(value = "LiveBonusPoolInvestRecord对象", description = "獎金池投入記錄")
public class LiveBonusPoolInvestRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用戶ID
	 */
	@ApiModelProperty(value = "用戶ID")
	private Long userId;
	/**
	 * 投入數量
	 */
	@ApiModelProperty(value = "投入數量")
	private BigDecimal amount;
	/**
	 * 獎品類型 0 普通回饋 1 大贏家
	 */
	@ApiModelProperty(value = "獎品類型 0 普通回饋 1 大贏家")
	private Integer prizeType;
	/**
	 * 回饋數量
	 */
	@ApiModelProperty(value = "回饋數量")
	private BigDecimal repayAmount;
	/**
	 * 回饋倍數
	 */
	@ApiModelProperty(value = "回饋倍數")
	private BigDecimal repayMultiple;
	/**
	 * 創建時間
	 */
	@ApiModelProperty(value = "創建時間")
	private LocalDateTime createTime;
	/**
	 * 更新時間
	 */
	@ApiModelProperty(value = "更新時間")
	private LocalDateTime updateTime;


}
