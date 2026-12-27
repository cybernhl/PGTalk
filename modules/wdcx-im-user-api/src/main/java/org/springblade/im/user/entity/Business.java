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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商家表实体类
 *
 * @author Tyd
 * @since 2020-03-19
 */
@Data
@TableName(value = "im_business", autoResultMap = true)
@ApiModel(value = "Business对象", description = "商家表")
public class Business implements Serializable {

	private static final long serialVersionUID = 1L;

	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用户id
	 */
	@ApiModelProperty(value = "用户id")
	private Long userId;
	/**
	 * 商家昵称
	 */
	@ApiModelProperty(value = "商家昵称")
	private String nickName;
	/**
	 * 商家头像
	 */
	@ApiModelProperty(value = "商家头像")
	private String avatar;
	/**
	 * 联系方式
	 */
	@ApiModelProperty(value = "联系方式")
	private String contact;
	/**
	 * 介绍
	 */
	@ApiModelProperty(value = "介绍")
	private String introduce;
	/**
	 * 图片
	 */
	@ApiModelProperty(value = "图片")
	private String images;
	/**
	 * 地址
	 */
	@ApiModelProperty(value = "地址")
	private String address;
	/**
	 * 经度
	 */
	@ApiModelProperty(value = "经度")
	private String longitude;
	/**
	 * 纬度
	 */
	@ApiModelProperty(value = "纬度")
	private String latitude;
	/**
	 * 扩展数据
	 */
	@ApiModelProperty(value = "扩展数据", example = "{ \"account\": \"1111111111\", \"bankBranch\": \"横岗支行\", \"bankName\": \"中国银行\", \"payee\": \"达达\" }")
	@TableField(value = "extend_data", typeHandler = FastjsonTypeHandler.class)
	private BusinessExtendData extendData;
	/**
	 * 商家分类
	 */
	@ApiModelProperty(value = "商家分类")
	private String type;

	/**
	 * 状态
	 */
	@ApiModelProperty(value = "状态")
	private Integer status;

	/**
	 * 结账期限
	 */
	@ApiModelProperty(value = "结账期限 0 7天 1 14天")
	private Integer checkoutPeriod;

	/**
	 * 手续费
	 */
	@ApiModelProperty(value = "手续费")
	private BigDecimal handlingFee;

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
	 * 地区
	 */
	@ApiModelProperty(value = "地区")
	private String country;
	/**
	 * 地区名称
	 */
	@ApiModelProperty(value = "地区名称")
	private String countryName;

	/**
	 * 省
	 */
	@ApiModelProperty(value = "省")
	private String province;
	/**
	 * 省级名称
	 */
	@ApiModelProperty(value = "省级名称")
	private String provinceName;

	/**
	 * 市
	 */
	@ApiModelProperty(value = "市")
	private String city;

	/**
	 * 市级名称
	 */
	@ApiModelProperty(value = "市级名称")
	private String cityName;

	/**
	 * 区
	 */
	@ApiModelProperty(value = "区")
	private String district;

	/**
	 * 区级名称
	 */
	@ApiModelProperty(value = "区级名称")
	private String districtName;

	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;

	/**
	 * 代理商
	 */
	@ApiModelProperty(value = "代理商")
	private Long agentId;

	/**
	 * 结账类型 0 : 独立 1: 统一
	 */
	@ApiModelProperty(value = "结账类型 0 : 独立 1: 统一")
	private Integer checkoutType;

	/**
	 * 是否在app展示 0 不顯示  1 顯示
	 */
	@ApiModelProperty(value = "是否在app展示 0 不顯示  1 顯示")
	private Integer isAppShow;

	/**
	 * 是否創建發票 0 否 1 是
	 */
	@ApiModelProperty(value = "是否創建發票 0 否 1 是")
	private Integer isCreateInvoice;

	/**
	 * 開票方式 0 個人 1 公司
	 */
	@ApiModelProperty(value = "開票方式 0 個人 1 公司")
	private Integer createInvoiceType;
}
