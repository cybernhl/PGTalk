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

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 大車隊叫車記錄实体类
 *
 * @author BladeX
 * @since 2021-12-08
 */
@Data
@TableName("im_call_taxi_record")
@ApiModel(value = "CallTaxiRecord对象", description = "大車隊叫車記錄")
public class CallTaxiRecord implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主鍵
	 */
	@ApiModelProperty(value = "主鍵")
	private Long id;
	/**
	 * 用戶ID
	 */
	@ApiModelProperty(value = "用戶ID")
	private Long userId;
	/**
	 * 大車隊訂單號
	 */
	@ApiModelProperty(value = "大車隊訂單號")
	private String orderId;
	/**
	 * 任務編號
	 */
	@ApiModelProperty(value = "任務編號")
	private String jobId;
	/**
	 * 乘客姓名
	 */
	@ApiModelProperty(value = "乘客姓名")
	private String custName;
	/**
	 * 乘客聯絡電話
	 */
	@ApiModelProperty(value = "乘客聯絡電話")
	private String custPhone;
	/**
	 * 乘客稱謂
	 */
	@ApiModelProperty(value = "乘客稱謂")
	private String custTitle;
	/**
	 * 訂車種類 0 即時訂單 1 預約訂單
	 */
	@ApiModelProperty(value = "訂車種類 0 即時訂單 1 預約訂單")
	private Integer srvType;
	/**
	 * 訂車數量
	 */
	@ApiModelProperty(value = "訂車數量")
	private Integer amount;
	/**
	 * 訂車時間
	 */
	@ApiModelProperty(value = "訂車時間")
	private LocalDateTime bookTime;
	/**
	 * 訂車地址
	 */
	@ApiModelProperty(value = "訂車地址")
	private String address;
	/**
	 * 目標地址
	 */
	@ApiModelProperty(value = "目標地址")
	private String targetAddress;
	/**
	 * 備註
	 */
	@ApiModelProperty(value = "備註")
	private String memo;
	/**
	 * 付款方式 0 現金 1 信用卡 2 乘車券 7 linepay 32 綁定付款 33 車上實體信用卡
	 */
	@ApiModelProperty(value = "付款方式 0 現金 1 信用卡 2 乘車券 7 linepay 32 綁定付款 33 車上實體信用卡")
	private Integer paidType;
	/**
	 * 特殊需求
	 */
	@ApiModelProperty(value = "特殊需求")
	private String specOrder;
	/**
	 * 車型 0 小黃車 1 舒適性 2 豪華型 3 商務型
	 */
	@ApiModelProperty(value = "車型 0 小黃車 1 舒適性 2 豪華型 3 商務型")
	private Integer carType;
	/**
	 * 計價倍率
	 */
	@ApiModelProperty(value = "計價倍率")
	private Integer rate;
	/**
	 * 任務狀態 1 搜車中 2 查無車輛 3 等車中 4 任務進行中 5 任務完成 6 任務已取消 7 司機取消任務 8 司機等候逾時取消 9 乘客回報未上車
	 */
	@ApiModelProperty(value = "任務狀態 1 搜車中 2 查無車輛 3 等車中 4 任務進行中 5 任務完成 6 任務已取消 7 司機取消任務 8 司機等候逾時取消 9 乘客回報未上車")
	private Integer traState;
	/**
	 * 隊員編號
	 */
	@ApiModelProperty(value = "隊員編號")
	private String carNo;
	/**
	 * 是否已上車 0 未上車 1 已上車
	 */
	@ApiModelProperty(value = "是否已上車 0 未上車 1 已上車")
	private Integer inCar;
	/**
	 * 司機訊息
	 */
	@ApiModelProperty(value = "司機訊息")
	private String driverInfo;
	/**
	 * 預計到達時間
	 */
	@ApiModelProperty(value = "預計到達時間")
	private LocalDateTime arriveTime;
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
