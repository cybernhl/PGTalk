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
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 演唱會場次实体类
 *
 * @author BladeX
 * @since 2022-03-21
 */
@Data
@TableName("im_concert_schedule")
@ApiModel(value = "ConcertSchedule对象", description = "演唱會場次")
public class ConcertSchedule implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 活動ID
	 */
	@ApiModelProperty(value = "活動ID")
	private Long activityId;
	/**
	 * 活動場次
	 */
	@ApiModelProperty(value = "活動場次")
	private String schedule;
	/**
	 * 活動日期
	 */
	@ApiModelProperty(value = "活動日期")
	private LocalDate activityDate;
	/**
	 * 開始時間
	 */
	@ApiModelProperty(value = "開始時間")
	private String beginTime;
	/**
	 * 結束時間
	 */
	@ApiModelProperty(value = "結束時間")
	private String endTime;
	/**
	 * 活動地點
	 */
	@ApiModelProperty(value = "活動地點")
	private String address;
	/**
	 * 場位圖
	 */
	@ApiModelProperty(value = "場位圖")
	private String seatImgs;
	/**
	 * 注意事項
	 */
	@ApiModelProperty(value = "注意事項")
	private String attentionDesc;
	/**
	 * 狀態 0 正常 1 刪除
	 */
	@ApiModelProperty(value = "狀態 0 正常 1 刪除")
	private Integer isDeleted;
	/**
	 * 排序
	 */
	@ApiModelProperty(value = "排序")
	private Integer sort;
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
