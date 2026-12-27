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
import lombok.EqualsAndHashCode;
import org.springblade.im.live.entity.LiveUser;

/**
 * 主播数据传输对象实体类
 *
 * @author BladeX
 * @since 2021-01-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LiveUserDTO extends LiveUser {
	private static final long serialVersionUID = 1L;

	private String begTime;
	private String endTime;
	private Integer userStatus;
	private Long liveClassifyId;
	@ApiModelProperty("直播收益开始时间")
	private String incomeBegTime;
	@ApiModelProperty("直播收益结束时间")
	private String incomeEndTime;
	@ApiModelProperty("直播状态")
	private Integer liveStatus;
}
