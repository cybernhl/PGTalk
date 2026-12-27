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
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 外送服务配置实体类
 *
 * @author BladeX
 * @since 2021-09-22
 */
@Data
@TableName("im_delivery_config")
@ApiModel(value = "DeliveryConfig对象", description = "外送服务配置")
public class DeliveryConfig implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 车型
	 */
	@ApiModelProperty(value = "车型")
	private String carModel;
	/**
	 * 图标
	 */
	@ApiModelProperty(value = "图标")
	private String avatar;
	/**
	 * 车型描述
	 */
	@ApiModelProperty(value = "车型描述")
	private String carModelDesc;
	/**
	 * 车型规格
	 */
	@ApiModelProperty(value = "车型规格")
	private String carModelStandard;
	/**
	 * 服务费收费类型 0 按比例 1 固定
	 */
	@ApiModelProperty(value = "服务费收费类型 0 固定 1 按比例 ")
	private Integer handlingFeeType;
	/**
	 * 服务费
	 */
	@ApiModelProperty(value = "服务费")
	private BigDecimal handlingFee;
	/**
	 * 附加服务
	 */
	@ApiModelProperty(value = "附加服务")
	private String specialService;
	/**
	 * 车型ID
	 */
	@ApiModelProperty(value = "车型ID")
	private String carModelKey;
	/**
	 * 状态
	 */
	@ApiModelProperty(value = "状态 0 下架 1 上架")
	private Integer status;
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
