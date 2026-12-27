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

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.activity.model.game.vo.RewardInfo;
import org.springblade.activity.service.IGameActivityPrizeService;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.GameActivityPrize;
import org.springblade.im.mapper.GameActivityPrizeMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 遊戲活动奖品 服务实现类
 *
 * @author BladeX
 * @since 2022-11-01
 */
@Service
public class GameActivityPrizeServiceImpl extends ServiceImpl<GameActivityPrizeMapper, GameActivityPrize> implements IGameActivityPrizeService {

	@Override
	@Cacheable(cacheNames = "GameActivityPrizeCache#86400", key = "#prizeId")
	public List<RewardInfo> getPrizeReward(Long prizeId) {
		GameActivityPrize gameActivityPrize = this.getById(prizeId);
		if (Func.isEmpty(gameActivityPrize)) {
			return new ArrayList<>();
		}
		return JSONArray.parseArray(gameActivityPrize.getPrizeExtras(), RewardInfo.class).stream().peek(item -> item.setPrizeName(gameActivityPrize.getPrizeName())).collect(Collectors.toList());
	}
}
