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
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 演唱會活動实体类
 *
 * @author BladeX
 * @since 2022-02-09
 */
@Data
@TableName("im_concert_activity")
@ApiModel(value = "ConcertActivity对象", description = "演唱會活動")
public class ConcertActivity implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 活動名
	 */
	@ApiModelProperty(value = "活動名")
	private String name;
	/**
	 * 商家ID
	 */
	@ApiModelProperty(value = "商家ID")
	private Long businessId;
	/**
	 * 檢票用戶
	 */
	@ApiModelProperty(value = "檢票用戶")
	private String wicketUser;
	/**
	 * 主播ID
	 */
	@ApiModelProperty(value = "主播ID")
	private Long anchorId;
	/**
	 * 封面
	 */
	@ApiModelProperty(value = "封面")
	private String cover;
	/**
	 * banner位
	 */
	@ApiModelProperty(value = "banner位")
	private String banner;
	/**
	 * 機構
	 */
	@ApiModelProperty(value = "機構")
	private String institution;
	/**
	 * 演唱會類型 0 校園演唱會 1 大型演唱會
	 */
	@ApiModelProperty(value = "演唱會類型 0 校園演唱會 1 大型演唱會")
	private Integer type;
	/**
	 * 活動地址
	 */
	@ApiModelProperty(value = "活動地址")
	private String address;
	/**
	 * 活動介紹
	 */
	@ApiModelProperty(value = "活動介紹")
	private String introduce;
	/**
	 * 注意事項
	 */
	@ApiModelProperty(value = "注意事項")
	private String attentionDesc;
	/**
	 * 郵件模板
	 */
	@ApiModelProperty(value = "郵件模板")
	private String mailTemplate;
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
	 * 狀態 0 禁用 1 啟用
	 */
	@ApiModelProperty(value = "狀態 0 禁用 1 啟用")
	private Integer status;
	/**
	 * 排序
	 */
	@ApiModelProperty(value = "排序")
	private Integer sort;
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
	/**
	 * 是否可退票
	 */
	@ApiModelProperty(value = "是否可退票 0 否 1 是")
	private Integer ifRefund;

	/**
	 * 退票說明
	 */
	@ApiModelProperty(value = "退票說明")
	private String refundDesc;
}
