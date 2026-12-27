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
package org.springblade.im.live.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 直播機器人對話模板內容数据传输对象实体类
 *
 * @author BladeX
 * @since 2022-06-08
 */
@Data
public class LiveRobotTalkTemplateContentDTO implements Serializable {

	@ApiModelProperty(value = "當前內容id")
	private Long contentId;

	@ApiModelProperty(value = "模板id")
	private Long templateId;

	@ApiModelProperty(value = "角色名")
	private String roleName;

	@ApiModelProperty(value = "内容")
	private String content;

	@ApiModelProperty(value = "是否在前面插入")
	private Boolean insertFront;

}
