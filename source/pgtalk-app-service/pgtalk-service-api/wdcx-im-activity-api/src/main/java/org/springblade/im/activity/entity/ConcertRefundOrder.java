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
 * 演唱會退票記錄实体类
 *
 * @author BladeX
 * @since 2022-03-23
 */
@Data
@TableName("im_concert_refund_order")
@ApiModel(value = "ConcertRefundOrder对象", description = "演唱會退票記錄")
public class ConcertRefundOrder implements Serializable {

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
	 * 商家ID
	 */
	@ApiModelProperty(value = "商家ID")
	private Long businessId;
	/**
	 * 姓名
	 */
	@ApiModelProperty(value = "姓名")
	private String name;
	/**
	 * 訂單號
	 */
	@ApiModelProperty(value = "訂單號")
	private String orderNo;
	/**
	 * 門票類型 0 會員票 1 學生票 2 校外票 3 大型演唱會門票 4 身心障礙優惠票 5 身心障礙陪同票
	 */
	@ApiModelProperty(value = "門票類型 0 會員票 1 學生票 2 校外票 3 大型演唱會門票 4 身心障礙優惠票 5 身心障礙陪同票")
	private Integer ticketType;
	/**
	 * 演唱會類型 0 校園演唱會 1 大型演唱會
	 */
	@ApiModelProperty(value = "演唱會類型 0 校園演唱會 1 大型演唱會")
	private Integer concertType;
	/**
	 * 訂單金額
	 */
	@ApiModelProperty(value = "訂單金額")
	private BigDecimal payment;
	/**
	 * 手續費
	 */
	@ApiModelProperty(value = "手續費")
	private BigDecimal handlingFee;
	/**
	 * 退款金額
	 */
	@ApiModelProperty(value = "退款金額")
	private BigDecimal refundAmount;
	/**
	 * 支付類型 0 PGP 1 信用卡
	 */
	@ApiModelProperty(value = "支付類型 0 PGP 1 信用卡")
	private Integer payType;
	/**
	 * 是否購買陪同票 0 否 1 是
	 */
	@ApiModelProperty(value = "是否購買陪同票 0 否 1 是")
	private Integer accompany;
	/**
	 * 支付時間
	 */
	@ApiModelProperty(value = "支付時間")
	private LocalDateTime payTime;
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
