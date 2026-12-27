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

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import org.springblade.activity.service.ITalkMoneyActivityRandomAwardService;
import org.springblade.common.utils.Arithmetic;
import org.springblade.common.utils.Prize;
import org.springblade.im.activity.entity.TalkMoneyActivityRandomAward;
import org.springblade.im.mapper.TalkMoneyActivityRandomAwardMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * TalkMoney活动随机奖励 服务实现类
 *
 * @author BladeX
 * @since 2021-05-07
 */
@Service
public class TalkMoneyActivityRandomAwardServiceImpl extends ServiceImpl<TalkMoneyActivityRandomAwardMapper, TalkMoneyActivityRandomAward> implements ITalkMoneyActivityRandomAwardService {

	@Override
	public List<TalkMoneyActivityRandomAward> getActivityAwardList(Integer activityType) {
		return this.lambdaQuery().eq(TalkMoneyActivityRandomAward::getActivityType, activityType).orderByAsc(TalkMoneyActivityRandomAward::getAwardAmount).list();
	}

	@Override
	public Integer numberOfAwardRemaining(Integer activityType) {
		Map<String, Object> map = this.getMap(Wrappers.<TalkMoneyActivityRandomAward>query().select("IFNULL(sum(remain_amount), 0) as total").lambda().eq(TalkMoneyActivityRandomAward::getActivityType, activityType));
		return Integer.parseInt(map.get("total").toString());
	}

	@Override
	public boolean refreshReward(Integer activityType) {
		return this.lambdaUpdate().setSql("remain_amount = amount").eq(TalkMoneyActivityRandomAward::getActivityType, activityType).update();
	}

	@Override
	public TalkMoneyActivityRandomAward calculateActivityAward(Integer activityType) {
		List<TalkMoneyActivityRandomAward> activityAwardList = getActivityAwardList(activityType);
		Map<Integer, TalkMoneyActivityRandomAward> awardMap = Maps.newHashMap();
		// 得到各奖品的概率列表
		List<Prize> quantity = new ArrayList<Prize>(activityAwardList.size());
		for (int i = 0; i < activityAwardList.size(); i++) {
			TalkMoneyActivityRandomAward award = activityAwardList.get(i);
			Integer remainNum = award.getRemainAmount();
			if (remainNum == 0) {
				continue;
			}
			quantity.add(new Prize(i, remainNum));
			awardMap.put(i, award);
		}
		int index = Arithmetic.lottery(quantity);
		TalkMoneyActivityRandomAward activityAward = null;
		if (index >= 0) {
			activityAward = awardMap.get(index);
		}
		return activityAward;
	}
}
