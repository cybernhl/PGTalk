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
import java.util.Date;

/**
 * 广告实体类
 *
 * @author BladeX
 * @since 2020-06-03
 */
@Data
@TableName("im_advert")
@ApiModel(value = "Advert对象", description = "广告")
public class Advert implements Serializable {

	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键")
	@TableId(value = "id", type = IdType.AUTO)
	private Long id;
	/**
	 * 标题
	 */
	@ApiModelProperty(value = "标题")
	private String title;
	/**
	 * 副標題
	 */
	@ApiModelProperty(value = "副標題")
	private String subTitle;
	/**
	 * 封面
	 */
	@ApiModelProperty(value = "封面")
	private String cover;
	/**
	 * 跳轉類型 0 商家 1 內部鏈接 2 外部鏈接 3 簽到活動 4 外部app
	 */
	@ApiModelProperty(value = "跳轉類型 0 商家 1 內部鏈接 2 外部鏈接 3 簽到活動 4 外部app")
	private Integer type;
	/**
	 * 广告类型 0 平台广告 1 商家活动广告
	 */
	@ApiModelProperty(value = "广告类型 0 平台广告 1 商家活动广告 2 CQ2理髮 3 應用首頁Banner 5 宗教祭祀 6 首頁外部應用 7 直播首頁 8 直播廣告 9 直播間廣告 10 首頁補充輪播廣告")
	private Integer advertType;
	/**
	 * 内容
	 */
	@ApiModelProperty(value = "内容")
	private String content;
	/**
	 * 发布状态 0 未发布 1发布
	 */
	@ApiModelProperty(value = "发布状态 0 未发布 1发布")
	private Integer publishFlag;
	/**
	 * 外链
	 */
	@ApiModelProperty(value = "外链")
	private String outerLink;
	/**
	 * 发布时间
	 */
	@ApiModelProperty(value = "发布时间")
	private Date publishTime;
	/**
	 * 創建時間
	 */
	@ApiModelProperty(value = "創建時間")
	@TableField(fill = FieldFill.INSERT)
	private Date createTime;
	/**
	 * 操作人
	 */
	@ApiModelProperty(value = "操作人")
	private String operator;
	/**
	 * 更新時間
	 */
	@ApiModelProperty(value = "更新時間")
	@TableField(fill = FieldFill.INSERT_UPDATE)
	private Date updateTime;

	/**
	 * 是否推荐 0 否 1 是
	 */
	private Integer recommend;

	/**
	 * 排序
	 */
	private Integer sort;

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
	 * 類型  0：APP 首頁   1： PgMovie
	 */
	@ApiModelProperty(value = "類型  0：APP 首頁   1： PgMovie  2:直播電影廣告")
	private Integer appType;

	/**
	 * 是否設置下架時間
	 */
	@ApiModelProperty(value = "是否設置下架時間: 0 未設置  1 設置")
	private Integer isSetTakeDownTime;

	/**
	 * 上架時間
	 */
	@ApiModelProperty(value = "上架時間")
	private Date launchTime;

	/**
	 * 下架時間
	 */
	@ApiModelProperty(value = "下架時間")
	private Date takeDownTime;

	@ApiModelProperty(value = "前端是否跳轉提示 0 否 1 是")
	private Integer isShowJumpTips;

	@ApiModelProperty(value = "跳轉提示")
	private String jumpTips;
}
