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
package org.springblade.im.live.vo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.live.entity.LiveRoomRecord;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 直播记录视图实体类
 *
 * @author BladeX
 * @since 2021-01-22
 */
@Data
public class LivePlaybackRecordVO implements Serializable {

	@ApiModelProperty(value = "记录Id")
	private Long id;

	@ApiModelProperty(value = "主播id")
	private Long userId;

	@ApiModelProperty(value = "主播昵称")
	private String userName;

	@ApiModelProperty(value = "创建时间")
	private LocalDateTime createTime;

	@ApiModelProperty(value = "封面")
	private String bgImg;

	@ApiModelProperty(value = "标题")
	private String title;

	@ApiModelProperty(value = "录屏地址")
	private String recordingUrl;

	@ApiModelProperty(value = "录屏尺寸")
	private String recordingSize;
}
