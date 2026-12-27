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
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springblade.im.live.vo.LiveActivityPageDetail;
import org.springblade.im.live.vo.LiveActivityRoomDetail;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 直播榜單活動实体类
 *
 * @author BladeX
 * @since 2022-12-16
 */
@Data
@TableName(value = "im_live_activity", autoResultMap = true)
@ApiModel(value = "LiveActivity对象", description = "直播榜單活動")
public class LiveActivity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 活動ID
     */
    @ApiModelProperty(value = "活動ID")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    /**
     * 標題
     */
    @ApiModelProperty(value = "標題")
    private String title;
    /**
     * 活動開始時間
     */
    @ApiModelProperty(value = "活動開始時間")
    private LocalDateTime startTime;
    /**
     * 活動結束時間
     */
    @ApiModelProperty(value = "活動結束時間")
    private LocalDateTime endTime;
    /**
     * 鑽石計數量詞
     */
    @ApiModelProperty(value = "鑽石計數量詞")
    private String unitValue;
    /**
     * 排序
     */
    @ApiModelProperty(value = "排序")
    private Integer sort;
    /**
     * 直播間頁面詳情
     */
    @ApiModelProperty(value = "直播間頁面詳情")
    @TableField(value = "live_room_detail", typeHandler = FastjsonTypeHandler.class)
    private LiveActivityRoomDetail liveRoomDetail;
    /**
     * 活動頁面詳情
     */
    @ApiModelProperty(value = "活動頁面詳情")
    @TableField(value = "activity_page_detail", typeHandler = FastjsonTypeHandler.class)
    private LiveActivityPageDetail activityPageDetail;
    /**
     * 狀態 0 禁用 1 啟用
     */
    @ApiModelProperty(value = "狀態 0 禁用 1 啟用")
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
