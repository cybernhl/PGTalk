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

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.im.live.entity.VoiceChatReportData;

/**
 * 视图实体类
 *
 * @author BladeX
 * @since 2021-07-15
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "VoiceChatReportDataVO对象", description = "VoiceChatReportDataVO对象")
public class VoiceChatReportDataVO extends VoiceChatReportData {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "昵称")
	private String nickName;

	@ApiModelProperty(value = "代理商Id")
	private String agentId;

	@ApiModelProperty(value = "簽約類型 0 無 1 PGTalk官方 2 經紀公司")
	private Integer signedType;

	@ApiModelProperty(value = "签约公司")
	private String signedCompany;

	@ApiModelProperty(value = "是否推荐 0： 否 1： 是")
	private Integer isRecommend;

	@ApiModelProperty(value = "状态")
	private Integer userStatus;

	@ApiModelProperty(value = "未接通数")
	private Integer missCount;

	@ApiModelProperty(value = "接通率")
	private Integer connectRate;

}
