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
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 用户奖品兌換记录实体类
 *
 * @author BladeX
 * @since 2020-05-09
 */
@Data
@TableName(value = "im_user_prize_exchange_record", autoResultMap = true)
@ApiModel(value = "UserPrizeExchangeRecord对象", description = "用户奖品兌換记录")
public class  UserPrizeExchangeRecord implements Serializable {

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
	 * 奖品名稱
	 */
	@ApiModelProperty(value = "奖品編號")
	private Long prizeId;
	/**
	 * 奖品名稱
	 */
	@ApiModelProperty(value = "奖品名稱")
	private String prizeName;
	/**
	 * 獎品圖片
	 */
	@ApiModelProperty(value = "獎品圖片")
	private String prizeImage;
	/**
	 * 兌換條件
	 */
	@ApiModelProperty(value = "兌換條件")
	@TableField(value = "exchange_condition", typeHandler = FastjsonTypeHandler.class)
	private ExchangeCondition exchangeCondition;
	/**
	 * 聯係人
	 */
	@ApiModelProperty(value = "聯係人")
	private String contactPerson;
	/**
	 * 聯係電話
	 */
	@ApiModelProperty(value = "聯係電話")
	private String contactNumber;
	/**
	 * 價格
	 */
	@ApiModelProperty(value = "價格")
	private BigDecimal price;
	/**
	 * 用户备注
	 */
	@ApiModelProperty(value = "用户备注")
	private String userRemark;
	/**
	 * 關聯ID
	 */
	@ApiModelProperty(value = "關聯ID")
	private String associateId;
	/**
	 * 狀態 0 審核中 1 成功 2 取消
	 */
	@ApiModelProperty(value = "狀態 0 審核中 1 成功 2 取消")
	private Integer status;
	/**
	 * 完成時間
	 */
	@ApiModelProperty(value = "完成時間")
	private Date completeTime;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;
	/**
	 * 備注
	 */
	@ApiModelProperty(value = "備注")
	private String remark;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@TableField(fill = FieldFill.INSERT)
	private Date createTime;
	/**
	 * 修改时间
	 */
	@ApiModelProperty(value = "修改时间")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private Date updateTime;

}
