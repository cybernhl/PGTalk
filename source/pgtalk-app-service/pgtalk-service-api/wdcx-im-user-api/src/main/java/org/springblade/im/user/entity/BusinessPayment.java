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
package org.springblade.im.user.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 商家收款方式实体类
 *
 * @author BladeX
 * @since 2020-05-19
 */
@Data
@TableName("im_business_payment")
@ApiModel(value = "BusinessPayment对象", description = "商家收款方式")
public class BusinessPayment implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 商家id
	 */
	@ApiModelProperty(value = "商家id")
	private Long businessId;
	/**
	 * 用戶id
	 */
	@ApiModelProperty(value = "用戶id")
	private Long userId;
	/**
	 * 結賬類型
	 */
	@ApiModelProperty(value = "結賬類型")
	private Integer type;
	/**
	 * 銀行名稱
	 */
	@ApiModelProperty(value = "銀行名稱")
	private String bankName;
	/**
	 * 銀行支行
	 */
	@ApiModelProperty(value = "銀行支行")
	private String bankBranch;
	/**
	 * 賬號
	 */
	@ApiModelProperty(value = "賬號")
	private String account;
	/**
	 * 收款人
	 */
	@ApiModelProperty(value = "收款人")
	private String payee;
	/**
	 * 创建时间
	 */
	@TableField(fill = FieldFill.INSERT)
	@ApiModelProperty(value = "创建时间")
	private Date createTime;
	/**
	 * 修改时间
	 */
	@TableField(fill = FieldFill.INSERT_UPDATE)
	@ApiModelProperty(value = "修改时间")
	private Date updateTime;
}
