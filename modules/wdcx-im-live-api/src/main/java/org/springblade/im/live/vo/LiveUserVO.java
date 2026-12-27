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

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springblade.common.json.BigDecimalToStringSerialize;
import org.springblade.im.live.entity.LiveUser;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 主播视图实体类
 *
 * @author BladeX
 * @since 2021-01-19
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "LiveUserVO对象", description = "主播")
public class LiveUserVO extends LiveUser {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty(value = "主播状态 1：正常 0：禁播")
	private Integer userStatus;

	@ApiModelProperty(value = "关注人数")
	private Integer fansCount;

	@ApiModelProperty(value = "直播类型名称")
	private String liveClassifyName;

	@ApiModelProperty(value = "直播狀態")
	private Integer liveStatus;

	@ApiModelProperty(value = "最后开播时间")
	private Date lastOpenTime;

	@ApiModelProperty(value = "打赏收益总额")
	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	private BigDecimal consumptionMoney;

	@ApiModelProperty(value = "打赏总收益钻石")
	@JsonSerialize(using = BigDecimalToStringSerialize.class)
	private BigDecimal consumptionDiamond;

	@ApiModelProperty(value = "直播总时长")
	private Integer openMinute;

	@ApiModelProperty(value = "修改时间")
	private Date updateTime;

	private String nickName;

	private String headUrl;

	/**
	 * 开启鑒黃 0 否 1 是
	 */
	@ApiModelProperty(value = "是否开启鑒黃 0 否 1 是")
	private Integer openDetectYellow;
}
