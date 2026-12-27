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
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 宗教祈福記錄实体类
 *
 * @author BladeX
 * @since 2022-01-06
 */
@Data
@TableName("im_religious_blessing_record")
@ApiModel(value = "ReligiousBlessingRecord对象", description = "宗教祈福記錄")
public class ReligiousBlessingRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@TableId(value = "id", type = IdType.AUTO)
	@ApiModelProperty(value = "主鍵")
	private Long id;
	/**
	 * 用戶ID
	 */
	@ApiModelProperty(value = "用戶ID")
	private Long userId;
	/**
	 * 寺廟ID
	 */
	@ApiModelProperty(value = "寺廟ID")
	private Long templeId;
	/**
	 * 訂單號
	 */
	@ApiModelProperty(value = "訂單號")
	private String orderNo;
	/**
	 * 燈名
	 */
	@ApiModelProperty(value = "燈名")
	private String lightName;
	/**
	 * 祈福者姓名
	 */
	@ApiModelProperty(value = "祈福者姓名")
	private String blessingName;
	/**
	 * 祈福者地址
	 */
	@ApiModelProperty(value = "祈福者地址")
	private String blessingAddress;
	/**
	 * 祈福者電話
	 */
	@ApiModelProperty(value = "祈福者電話")
	private String blessingPhone;
	/**
	 * 祈福者性別 1 男 2 女
	 */
	@ApiModelProperty(value = "祈福者性別 1 男 2 女")
	private Integer blessingSex;
	/**
	 * 祈福者生日
	 */
	@ApiModelProperty(value = "祈福者生日")
	private String blessingBirthday;
	/**
	 * 時辰
	 */
	@ApiModelProperty(value = "時辰")
	private String blessingTime;
	/**
	 * 價格
	 */
	@ApiModelProperty(value = "價格")
	private BigDecimal price;

	/**
	 * 支付狀態 0 待支付 1 支付成功 2 支付失敗 3 支付取消
	 */
	@ApiModelProperty(value = "支付狀態 0 待支付 1 支付成功 2 支付失敗 3 支付取消")
	private Integer payStatus;

	/**
	 * 是否點燈 0 否 1 是
	 */
	@ApiModelProperty(value = "是否點燈 0 否 1 是")
	private Integer lightUp;
	/**
	 * 燈位圖
	 */
	@ApiModelProperty(value = "燈位圖")
	private String lightUpImg;
	/**
	 * 感謝圖
	 */
	@ApiModelProperty(value = "感謝圖")
	private String thankImg;
	/**
	 * 燈位
	 */
	@ApiModelProperty(value = "燈位")
	private String lightUpPlace;
	/**
	 * 點燈時間
	 */
	@ApiModelProperty(value = "點燈時間")
	private LocalDateTime lightUpTime;
	/**
	 * 到期時間
	 */
	@ApiModelProperty(value = "到期時間")
	private LocalDate expiredTime;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private String operator;
	/**
	 * 創建時間
	 */
	@ApiModelProperty(value = "創建時間")
	@TableField(fill = FieldFill.INSERT)
	private LocalDateTime createTime;
	/**
	 * 更新時間
	 */
	@ApiModelProperty(value = "更新時間")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private LocalDateTime updateTime;

}
