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
package org.springblade.im.operation.entity;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 商城商品類目管理实体类
 *
 * @author BladeX
 * @since 2022-11-10
 */
@Data
@TableName("im_store_product_category")
@ApiModel(value = "StoreProductCategory对象", description = "商城商品類目管理")
public class StoreProductCategory implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 分類名
	 */
	@ApiModelProperty(value = "分類名")
	private String name;
	/**
	 * 跳轉地址
	 */
	@ApiModelProperty(value = "跳轉地址")
	private String linkUrl;
	/**
	 * 圖標
	 */
	@ApiModelProperty(value = "圖標")
	private String icon;
	/**
	 * 排序
	 */
	@ApiModelProperty(value = "排序")
	private Integer sort;
	/**
	 * 狀態 0 下架 1 上架
	 */
	@ApiModelProperty(value = "狀態 0 下架 1 上架")
	private Integer status;
	/**
	 * 業務類型 0 熱門 1 導航欄
	 */
	@ApiModelProperty(value = "業務類型 0 熱門 1 導航欄")
	private Integer bizType;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private String operator;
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
