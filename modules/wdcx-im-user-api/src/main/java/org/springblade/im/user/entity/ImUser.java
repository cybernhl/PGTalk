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
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * 基础用户实体类
 *
 * @author Tyd
 * @since 2020-03-16
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("im_user")
@ApiModel(value = "User对象", description = "基础用户")
public class ImUser implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@JsonSerialize(using = ToStringSerializer.class)
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;

	@TableField("imNumber")
	private String imNumber;
	/**
	 * 姓名
	 */
	@ApiModelProperty(value = "姓名")
	private String name;
	@TableField("idNo")
	private String idNo;
	/**
	 * 昵称
	 */
	@ApiModelProperty(value = "昵称")
	@TableField("nickName")
	private String nickName;

	@TableField("realName")
	private String realName;
	/**
	 * 密码
	 */
	@ApiModelProperty(value = "密码")
	private String pwd;
	/**
	 * 电话
	 */
	@ApiModelProperty(value = "电话")
	private String mobile;
	/**
	 * 邮箱
	 */
	@ApiModelProperty(value = "邮箱")
	private String mail;
	/**
	 * 性别0女1男
	 */
	@ApiModelProperty(value = "性别0女1男")
	private String sex;
	/**
	 * 生日
	 */
	@ApiModelProperty(value = "生日")
	private Long birthday;
	/**
	 * 签名
	 */
	@ApiModelProperty(value = "签名")
	private String sign;
	/**
	 * 省份id
	 */
	@ApiModelProperty(value = "省份id")
	private String province;
	/**
	 * 0不在线1在线
	 */
	@ApiModelProperty(value = "0不在线1在线")
	@TableField("isOnline")
	private Integer isOnline;
	/**
	 * //加好友是否要认证
	 */
	@ApiModelProperty(value = "//加好友是否要认证")
	@TableField("needAuth")
	private Integer needAuth;
	@TableField("searchMobile")
	@ApiModelProperty(value = "搜索手機號")
	private Integer searchMobile;
	@TableField("newNotification")
	private Integer newNotification;
	/**
	 * 市id
	 */
	@ApiModelProperty(value = "市id")
	private String city;
	/**
	 * 区县id
	 */
	@ApiModelProperty(value = "区县id")
	private String district;
	@TableField("createTime")
	private Long createTime;
	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String detail;
	/**
	 * 0未认证1已认证
	 */
	@ApiModelProperty(value = "0未认证1已认证")
	@TableField("isAuth")
	private Integer isAuth;
	/**
	 * 头像class或者url
	 */
	@ApiModelProperty(value = "头像class或者url")
	@TableField("headUrl")
	private String headUrl;
	@TableField("recommandUserId")
	private Long recommandUserId;
	/**
	 * 上次出现经度
	 */
	@ApiModelProperty(value = "上次出现经度")
	private String longitude;
	@TableField("feedBackImage")
	private String feedBackImage;
	/**
	 * 纬度
	 */
	@ApiModelProperty(value = "纬度")
	private String latitude;
	private String bgurl;
	@ApiModelProperty(value = "是否刪除 0 否 1 是")
	private Integer isdelete;
	private Integer userGroupId;
	/**
	 * 上次登录时间
	 */
	@ApiModelProperty(value = "上次登录时间")
	private Long lastLoginTime;
	/**
	 * 上次登录IP
	 */
	@ApiModelProperty(value = "上次登录IP")
	private String lastLoginIp;
	/**
	 * 国家区号
	 */
	@ApiModelProperty(value = "国家区号")
	@TableField("contryCode")
	private String contryCode;
	/**
	 * 积分
	 */
	@ApiModelProperty(value = "积分")
	private Integer integral;
	private String userName;
	private Integer freeze;

	/**
	 * 状态
	 */
	@ApiModelProperty(value = "状态 0 凍結 1 正常 ")
	private Integer status;

	/**
	 * 是否商家
	 */
	@ApiModelProperty(value = "是否商家 0 否 1 是")
	private Integer isBusiness;

	/**
	 * 盐
	 */
	@ApiModelProperty(value = "盐")
	private String salt;

	/**
	 * 手机条码
	 */
	@ApiModelProperty(value = "手机条码")
	private String phoneCode;

	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;

	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	private Long updateTime;

	/**
	 * 备注
	 */
	@ApiModelProperty(value = "备注")
	private String remark;

	/**
	 * 官方账号标識
	 */
	@ApiModelProperty(value = "官方账号标識")
	private Integer isOfficialStar;

}
