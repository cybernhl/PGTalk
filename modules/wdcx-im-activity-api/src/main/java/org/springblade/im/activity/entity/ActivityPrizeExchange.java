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

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 奖品管理实体类
 *
 * @author BladeX
 * @since 2020-05-09
 */
@Data
@TableName(value = "im_activity_prize_exchange", autoResultMap = true)
@ApiModel(value = "ActivityPrizeExchange对象", description = "奖品管理")
public class ActivityPrizeExchange implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 奖品名稱
	 */
	@NotBlank(message = "奖品名稱不能为空")
	@ApiModelProperty(value = "奖品名稱")
	private String prizeName;
	/**
	 * 獎品圖片
	 */
	@NotBlank(message = "獎品圖片不能为空")
	@ApiModelProperty(value = "獎品圖片")
	private String prizeImage;
	/**
	 * 獎品說明
	 */
	@NotBlank(message = "獎品說明不能为空")
	@ApiModelProperty(value = "獎品說明")
	private String prizeExplanation;
	/**
	 * 数量
	 */
	@NotNull(message = "獎品数量不能为空")
	@ApiModelProperty(value = "数量")
	private Integer amount;
	/**
	 * 價格
	 */
	@ApiModelProperty(value = "價格")
	private BigDecimal price;
	/**
	 * 剩余数量
	 */
	@ApiModelProperty(value = "剩余数量")
	private Integer remainNum;
	/**
	 * 狀態 0 下架 1 上架
	 */
	@NotNull(message = "狀態不能为空")
	@ApiModelProperty(value = "狀態 0 下架 1 上架")
	private Integer status;
	/**
	 * 兌換條件
	 */
	@ApiModelProperty(value = "兌換條件")
	private String exchangeCondition;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;
	/**
	 * 創建時間
	 */
	@ApiModelProperty(value = "創建時間")
	@TableField(fill = FieldFill.INSERT)
	private Date createTime;
	/**
	 * 更新時間
	 */
	@ApiModelProperty(value = "更新時間")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private Date updateTime;


}
