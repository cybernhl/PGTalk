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
package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.activity.service.IGameActivityRecordService;
import org.springblade.im.activity.entity.GameActivityRecord;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.mapper.GameActivityRecordMapper;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * 遊戲活动抽奖记录 服务实现类
 *
 * @author BladeX
 * @since 2022-11-01
 */
@Service
public class GameActivityRecordServiceImpl extends ServiceImpl<GameActivityRecordMapper, GameActivityRecord> implements IGameActivityRecordService {

	/**
	 * 存在當天的抽獎記錄
	 *
	 * @author Tyd
	 * @date 2022-11-01 15:30
	 */
	@Override
	public boolean isExistLotteryRecordByDay(Long userId, Long gameId, Integer count) {
		Date now = DateUtils.now();
		Date startTime = DateUtils.getStartTime(now);
		Date endTime = DateUtils.getEndTime(now);
		return this.lambdaQuery().eq(GameActivityRecord::getUserId, userId).eq(GameActivityRecord::getGameId, gameId).between(GameActivityRecord::getCreateTime, startTime, endTime).count() >= count;
	}

}
