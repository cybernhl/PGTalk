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

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用戶演唱會票據信息
 *
 * @author Tyd
 * @date 2022-02-10 14:30
 */
@Data
public class UserConcertTicketInfoVO implements Serializable {

	@ApiModelProperty(value = "訂單號")
	private String orderNo;

	@ApiModelProperty(value = "抽獎編號")
	private Long userId;

	@ApiModelProperty(value = "活動ID")
	private Long activityId;

	@ApiModelProperty(value = "商家ID")
	private Long businessId;

	@ApiModelProperty(value = "主播ID")
	private Long anchorId;

	@ApiModelProperty(value = "活動名")
	private String activityName;

	@ApiModelProperty(value = "封面")
	private String cover;

	@ApiModelProperty(value = "活動地址")
	private String address;

	@ApiModelProperty(value = "活動日期")
	private LocalDate activityDate;

	@ApiModelProperty(value = "演唱會類型 0 校園演唱會 1 大型演唱會")
	private Integer type;

	@ApiModelProperty(value = "開始時間")
	private String beginTime;

	@ApiModelProperty(value = "結束時間")
	private String endTime;

	@ApiModelProperty(value = "門票ID")
	private Long ticketId;

	@ApiModelProperty(value = "門票名")
	private String ticketName;

	@ApiModelProperty(value = "門票類型 0 會員票 1 學生票 2 校外票 3 大型演唱會門票 4 身心障礙優惠票 5 身心障礙陪同票")
	private Integer ticketType;

	@ApiModelProperty(value = "姓名")
	private String fullName;

	@ApiModelProperty(value = "身份號碼")
	private String idNumber;

	@ApiModelProperty(value = "售價")
	private BigDecimal price;

	@ApiModelProperty(value = "陪同票價")
	private BigDecimal accompanyPrice;

	@ApiModelProperty(value = "訂單價格")
	private BigDecimal totalAmount;

	@ApiModelProperty(value = "用戶實際支付金額")
	private BigDecimal realMoney;

	@ApiModelProperty(value = "支付狀態 0 待支付 1 支付成功 2 支付失敗 3 支付取消 4 已退款")
	private Integer payStatus;

	@ApiModelProperty(value = "審核狀態 0 審核中 1 審核成功 2 審核失敗")
	private Integer auditStatus;

	@ApiModelProperty(value = "下單時間")
	private LocalDateTime createTime;

	@ApiModelProperty(value = "審核時間")
	private LocalDateTime auditTime;

	@ApiModelProperty(value = "最後支付時間")
	private LocalDateTime lastPayTime;

	@ApiModelProperty(value = "訂單支付時間")
	private LocalDateTime payTime;

	@ApiModelProperty(value = "門票狀態 0 待使用 1 已使用 2 已過期")
	private Integer ticketStatus;

	@ApiModelProperty(value = "檢票用戶")
	private String wicketUser;

	@ApiModelProperty(value = "是否購買陪同票 0 否 1 是")
	private Integer accompany;

	@ApiModelProperty(value = "是否可退票 0 否 1 是")
	private Integer ifRefund;

	@ApiModelProperty(value = "優惠券ID")
	private String couponId;

	@ApiModelProperty(value = "支付類型 0 PGP 1 信用卡")
	private Integer payType;

	@ApiModelProperty(value = "審核備註")
	private String auditRemark;

	@ApiModelProperty(value = "注意事項")
	private String attentionDesc;

	@ApiModelProperty(value = "陪同票名")
	private String accompanyTicketName;

}
