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
package org.springblade.im.third.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 应用程序实体类
 *
 * @author BladeX
 * @since 2020-12-25
 */
@Data
@TableName("im_application")
@ApiModel(value = "Application对象", description = "应用程序")
public class Application implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 应用名称
	 */
	@ApiModelProperty(value = "应用名称")
	private String name;
	/**
	 * 介紹
	 */
	@ApiModelProperty(value = "介紹")
	private String introduction;
	/**
	 * 业务类型 0 欢乐天地 1 合作商家
	 */
	@ApiModelProperty(value = "业务类型 0 欢乐天地 1 合作商家")
	private Integer bizType;
	/**
	 * 应用类型 default 默认 dw 多多钱包 cq CQ理发
	 */
	@ApiModelProperty(value = "应用类型 default 默认 dw 多多钱包 cq CQ理发")
	private String appType;
	/**
	 * 開啟方式 0 內部 1 外部
	 */
	@ApiModelProperty(value = "開啟方式 0 內部 1 外部 ")
	private Integer openType;
	/**
	 * 是否携带token 0 否 1 是
	 */
	@ApiModelProperty(value = "是否携带token 0 否 1 是")
	private Integer carryToken;
	/**
	 * 状态 0 下架 1 上架
	 */
	@ApiModelProperty(value = "状态 0 下架 1 上架")
	private Integer status;
	/**
	 * 排序
	 */
	@ApiModelProperty(value = "排序")
	private Integer sort;
	/**
	 * 链接
	 */
	@ApiModelProperty(value = "链接")
	private String appUrl;
	/**
	 * logo
	 */
	@ApiModelProperty(value = "logo")
	private String appLogo;
	/**
	 * 扩展数据
	 */
	@ApiModelProperty(value = "扩展数据")
	private String extendData;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;
	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	@TableField(fill = FieldFill.INSERT)
	private Date createTime;
	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private Date updateTime;

	/**
	 * 显示位置 0 快捷功能 1 浮窗
	 */
	@ApiModelProperty(value = "显示位置 0 快捷功能 1 浮窗 ")
	private Integer showPosition;

	/**
	 * 是否直接打开 0 否 1 是
	 */
	@ApiModelProperty(value = "是否直接打开 0 否 1 是 ")
	private Integer directOpen;

	@ApiModelProperty(value = "前端是否跳轉提示 0 否 1 是")
	private Integer isShowJumpTips;

	@ApiModelProperty(value = "跳轉提示")
	private String jumpTips;

}
