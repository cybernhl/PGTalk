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
package org.springblade.im.live.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.common.json.BigDecimalToStringSerialize;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 直播活動禮物实体类
 *
 * @author BladeX
 * @since 2022-12-16
 */
@Data
@TableName("im_live_activity_gift")
@ApiModel(value = "LiveActivityGift对象", description = "直播活動禮物")
public class LiveActivityGift implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 禮物ID
     */
    @ApiModelProperty(value = "禮物ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 活動ID
     */
    @ApiModelProperty(value = "活動ID")
    private Long activityId;
    /**
     * 礼物名称
     */
    @ApiModelProperty(value = "礼物名称")
    private String name;
    /**
     * 价值
     */
    @ApiModelProperty(value = "价值")
    @JsonSerialize(using = BigDecimalToStringSerialize.class)
    private BigDecimal price;
    /**
     * 礼物图标
     */
    @ApiModelProperty(value = "礼物图标")
    private String icon;
    /**
     * 状态 1：启用 0：未启用
     */
    @ApiModelProperty(value = "状态 1：启用 0：未启用")
    private Integer status;
    /**
     * 禮物類型 0 普通禮物 1 隨機禮物
     */
    @ApiModelProperty(value = "禮物類型 0 普通禮物 1 隨機禮物")
    private Integer giftType;
    /**
     * 禮物設置
     */
    @ApiModelProperty(value = "禮物設置", example = "禮物類型為0數據結構{\"giftType\":\"禮物類型0普通禮物1全屏禮物\",\"animationType\":\"動畫類型0GIF1SVGA\",\"animation\":\"動畫\"}\n" +
            "禮物類型為1數據結構{\"prizeId\":\"禮物ID\",\"amount\":\"數量\",\"threshold\":\"保底門檻\",\"bigPrize\":\"是否大獎0否1是\"}")
    private String giftSetting;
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


}
