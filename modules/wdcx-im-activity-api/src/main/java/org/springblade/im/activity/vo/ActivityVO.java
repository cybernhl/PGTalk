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
package org.springblade.im.activity.vo;

import io.swagger.annotations.ApiModelProperty;
import org.springblade.im.activity.entity.Activity;
import lombok.Data;
import lombok.EqualsAndHashCode;
import io.swagger.annotations.ApiModel;
import org.springblade.im.activity.entity.ActivityPrize;
import org.springblade.im.activity.entity.ActivityTime;

import java.util.List;

/**
 * 活动视图实体类
 *
 * @author BladeX
 * @since 2020-04-27
 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "ActivityVO对象", description = "活动")
public class ActivityVO extends Activity {

	private static final long serialVersionUID = 1L;

	@ApiModelProperty("參與人數")
	private Integer participate;

	@ApiModelProperty("中獎人數")
	private Integer winning;

	@ApiModelProperty("活動時間")
	private List<ActivityTime> activityTimes;

	@ApiModelProperty("活動獎品")
	private List<ActivityPrize> activityPrizes;
}
