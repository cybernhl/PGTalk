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

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 推广结算记录实体类
 *
 * @author BladeX
 * @since 2021-06-02
 */
@Data
@TableName("im_popularize_settlement_record")
@ApiModel(value = "PopularizeSettlementRecord对象", description = "推广结算记录")
public class PopularizeSettlementRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	private String id;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;
	/**
	 * 奖励数量
	 */
	@ApiModelProperty(value = "奖励数量")
	private BigDecimal reward;
	/**
	 * 推广人数
	 */
	@ApiModelProperty(value = "推广人数")
	private Integer popularizeCount;
	/**
	 * 消费金额
	 */
	@ApiModelProperty(value = "消费金额")
	private BigDecimal consumerMoney;
	/**
	 * 结算说明
	 */
	@ApiModelProperty(value = "结算说明")
	private String settlementDesc;
	/**
	 * 预计奖励
	 */
	@ApiModelProperty(value = "预计奖励")
	private BigDecimal forecastReward;
	/**
	 * 结算状态 0 审核中 1 结算中 2 已结算 3 审核失败
	 */
	@ApiModelProperty(value = "结算状态 0 审核中 1 结算中 2 已结算 3 审核失败")
	private Integer status;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;
	/**
	 * 关联id
	 */
	@ApiModelProperty(value = "关联id")
	private Long associateId;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;
	/**
	 * 审核时间
	 */
	@ApiModelProperty(value = "审核时间")
	private LocalDateTime reviewTime;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private LocalDateTime createTime;
	/**
	 * 修改时间
	 */
	@ApiModelProperty(value = "修改时间")
	private LocalDateTime updateTime;
	/**
	 * 完成时间
	 */
	@ApiModelProperty(value = "完成时间")
	private LocalDateTime completeTime;


}
