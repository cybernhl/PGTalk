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
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 電子發票信息記錄实体类
 *
 * @author lgq
 * @since 2020-12-24
 */
@Data
@TableName("im_electron_invoice")
@ApiModel(value = "ElectronInvoice对象", description = "電子發票信息記錄")
public class ElectronInvoice implements Serializable {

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
	 * 充值id
	 */
	@ApiModelProperty(value = "充值id")
	private String rechargeId;
	/**
	 * 發票金額
	 */
	@ApiModelProperty(value = "發票金額")
	private BigDecimal money;
	/**
	 * 特店編號
	 */
	@ApiModelProperty(value = "特店編號")
	private String merchantId;
	/**
	 * 特店自訂編號
	 */
	@ApiModelProperty(value = "特店自訂編號")
	private String relateNumber;
	/**
	 * 發票號碼
	 */
	@ApiModelProperty(value = "發票號碼")
	private String invoiceNo;
	/**
	 * 發票開立時間
	 */
	@ApiModelProperty(value = "發票開立時間")
	private Long invoiceDate;
	/**
	 * 隨機碼
	 */
	@ApiModelProperty(value = "隨機碼")
	private String randomNumber;

	/**
	 * 手機條碼
	 */
	@ApiModelProperty(value = "手機條碼")
	private String carrierNum;

	/**
	 * 審核用户id
	 */
	@ApiModelProperty(value = "審核用户id")
	private Long auditId;
	/**
	 * 審核用户名稱
	 */
	@ApiModelProperty(value = "審核用户名稱")
	private String auditName;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private Long createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	private Long updateTime;

	/**
	 * 狀態
	 */
	@ApiModelProperty(value = "狀態")
	private String type;

	/**
	 * 业务类型
	 * 信用卡場景  0 扫码支付 1 大车队 2 购买PGP 3 购买钻石 4 外送服务费 5 外送服务优先费 6 PGTV 7 宗教祈福 8 PG支付 9 演唱會
	 * 商家場景 0 提現手續費
	 */
	@ApiModelProperty(value = "业务类型  " +
		"信用卡場景  0 扫码支付 1 大车队 2 购买PGP 3 购买钻石 4 外送服务费 5 外送服务优先费 6 PGTV 7 宗教祈福 8 PG支付 9 演唱會 " +
		"商家場景 0 提現手續費")
	private Integer bizType;

	/**
	 * 備注
	 */
	@ApiModelProperty(value = "備注")
	private String remark;

	/**
	 * 業務場景 0 信用卡 1 商家
	 */
	@ApiModelProperty(value = "業務場景 0 信用卡 1 商家")
	private Integer bizScene;

	/**
	 * 發票類型 0 個人 1 公司
	 */
	@ApiModelProperty(value = "發票類型 0 個人 1 公司")
	private Integer invoiceType;

	/**
	 * 統一編號
	 */
	@ApiModelProperty(value = "統一編號")
	private String customerIdentifier;

	/**
	 * 抬頭
	 */
	@ApiModelProperty(value = "抬頭")
	private String customerName;

	/**
	 * 公司地址
	 */
	@ApiModelProperty(value = "公司地址")
	private String customerAddress;

	/**
	 * 發票接收郵箱
	 */
	@ApiModelProperty(value = "發票接收郵箱")
	private String customerEmail;
}
