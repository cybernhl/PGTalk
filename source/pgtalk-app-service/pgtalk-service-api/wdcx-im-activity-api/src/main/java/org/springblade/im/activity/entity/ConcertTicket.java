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

/**
 * 演唱會門票实体类
 *
 * @author BladeX
 * @since 2022-02-09
 */
@Data
@TableName("im_concert_ticket")
@ApiModel(value = "ConcertTicket对象", description = "演唱會門票")
public class ConcertTicket implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 活動ID
	 */
	@ApiModelProperty(value = "活動ID")
	private Long activityId;
	/**
	 * 場次ID
	 */
	@ApiModelProperty(value = "場次ID")
	private Long scheduleId;
	/**
	 * 票券圖標
	 */
	@ApiModelProperty(value = "票券圖標")
	private String ticketIcon;
	/**
	 * 門票名
	 */
	@ApiModelProperty(value = "門票名")
	private String ticketName;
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
	 * 售價
	 */
	@ApiModelProperty(value = "售價")
	private BigDecimal price;
	/**
	 * 門票數量
	 */
	@ApiModelProperty(value = "門票數量")
	private Integer amount;
	/**
	 * 剩餘數量
	 */
	@ApiModelProperty(value = "剩餘數量")
	private Integer remainNum;
	/**
	 * 注意事項
	 */
	@ApiModelProperty(value = "注意事項")
	private String attentionDesc;
	/**
	 * 郵件服務商
	 */
	@ApiModelProperty(value = "郵件服務商")
	private String mailService;
	/**
	 * 狀態 0 刪除 1 正常
	 */
	@ApiModelProperty(value = "狀態 0 正常 1 刪除")
	private Integer isDeleted;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@TableField(fill = FieldFill.INSERT)
	private LocalDateTime createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private LocalDateTime updateTime;


}
