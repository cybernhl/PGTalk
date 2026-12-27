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
package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.enums.IsEnable;
import org.springblade.im.live.entity.LiveRobotTask;
import org.springblade.im.mapper.LiveRobotTaskMapper;
import org.springblade.live.service.ILiveRobotTaskService;
import org.springframework.stereotype.Service;

/**
 * 直播機器人任務 服务实现类
 *
 * @author BladeX
 * @since 2022-04-24
 */
@Service
public class LiveRobotTaskServiceImpl extends ServiceImpl<LiveRobotTaskMapper, LiveRobotTask> implements ILiveRobotTaskService {

	@Override
	public LiveRobotTask getLiveRobotTask(Long anchorId) {
		return this.lambdaQuery()
			.eq(LiveRobotTask::getStatus, IsEnable.enabled.getCode())
			.apply("FIND_IN_SET({0},anchor_id)", anchorId)
			.orderByDesc(LiveRobotTask::getCreateTime)
			.last("Limit 1").one();
	}

}
