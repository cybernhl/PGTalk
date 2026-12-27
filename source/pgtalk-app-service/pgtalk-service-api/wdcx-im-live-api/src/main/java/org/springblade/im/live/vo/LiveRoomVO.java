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
import org.springblade.im.live.entity.LiveRoom;

import java.math.BigDecimal;

/**
 * 直播间视图实体类
 *
 * @author BladeX
 * @since 2021-01-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "LiveRoomVO对象", description = "直播间")
public class LiveRoomVO extends LiveRoom {
	private static final long serialVersionUID = 1L;

	@ApiModelProperty("直播id")
	private Long liveId;

	@ApiModelProperty("本场收益")
	private BigDecimal income;

	@ApiModelProperty("打赏人数")
	private Integer rewardNum;

	@ApiModelProperty("打赏收益")
	private BigDecimal rewardMoney;

	@ApiModelProperty("入房费用")
	private BigDecimal roomPay;

	@ApiModelProperty("入房凭证")
	private String token;

	@ApiModelProperty("鉴黄状态")
	private Boolean yellowDetectionStatus;

	@ApiModelProperty("投屏状态")
	private Boolean shareScreenStatus;
}
