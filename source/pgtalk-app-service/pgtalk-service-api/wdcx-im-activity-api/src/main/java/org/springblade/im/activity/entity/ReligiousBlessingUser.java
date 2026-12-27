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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 宗教祈福用戶实体类
 *
 * @author BladeX
 * @since 2022-01-10
 */
@Data
@TableName("im_religious_blessing_user")
@ApiModel(value = "ReligiousBlessingUser对象", description = "宗教祈福用戶")
public class ReligiousBlessingUser implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 用戶ID
	 */
	@ApiModelProperty(value = "用戶ID")
	private Long userId;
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
	 * 祈福者農曆
	 */
	@ApiModelProperty(value = "祈福者農曆")
	private String blessingBirthday;
	/**
	 * 祈福者國曆
	 */
	@ApiModelProperty(value = "祈福者國曆")
	private String blessingCalendar;
	/**
	 * 時辰
	 */
	@ApiModelProperty(value = "時辰")
	private String blessingTime;
	/**
	 * 創建時間
	 */
	@ApiModelProperty(value = "創建時間")
	private LocalDateTime createTime;
	/**
	 * 更新時間
	 */
	@ApiModelProperty(value = "更新時間")
	private LocalDateTime updateTime;


}
