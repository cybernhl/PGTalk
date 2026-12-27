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

import io.swagger.annotations.ApiModelProperty;
import org.springblade.im.live.entity.VoiceChatRecord;
import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.annotations.ApiModel;

/**
 * 声聊记录视图实体类
 *
 * @author BladeX
 * @since 2021-03-23
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "VoiceChatRecordVO对象", description = "声聊记录")
public class VoiceChatRecordVO extends VoiceChatRecord {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "主播昵称")
	private String voiceNickName;

	@ApiModelProperty(value = "用户昵称")
	private String nickName;

}
