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
import org.springblade.core.tool.utils.Func;
import org.springblade.im.live.entity.LiveBonusPool;
import org.springblade.im.live.entity.LiveBonusPoolInvestRecord;
import org.springblade.im.mapper.LiveBonusPoolInvestRecordMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.model.vo.BonusPoolInvestWinRecordVO;
import org.springblade.live.service.ILiveBonusPoolInvestRecordService;
import org.springblade.live.service.ILiveBonusPoolService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 獎金池投入記錄 服务实现类
 *
 * @author BladeX
 * @since 2022-11-14
 */
@Service
public class LiveBonusPoolInvestRecordServiceImpl extends ServiceImpl<LiveBonusPoolInvestRecordMapper, LiveBonusPoolInvestRecord> implements ILiveBonusPoolInvestRecordService {

	@Autowired
	private ILiveBonusPoolService liveBonusPoolService;

	@Override
	public List<BonusPoolInvestWinRecordVO> getLiveBonusPoolWinRecord() {
		LiveBonusPool liveBonusPool = liveBonusPoolService.getLiveBonusPool();
		if (Func.isEmpty(liveBonusPool)) {
			return new ArrayList<>();
		}
		List<LiveBonusPoolInvestRecord> list = this.lambdaQuery().ne(LiveBonusPoolInvestRecord::getPrizeType, -1)
			.ge(LiveBonusPoolInvestRecord::getRepayAmount, liveBonusPool.getRankThreshold())
			.last("Limit 5").orderByDesc(LiveBonusPoolInvestRecord::getCreateTime)
			.list();
		return list.stream().map(item -> {
			BonusPoolInvestWinRecordVO bonusPoolInvestWinRecordVO = new BonusPoolInvestWinRecordVO();
			ImUser user = PGTalkUserCache.getImUser(item.getUserId());
			if (Func.isEmpty(user)) {
				return null;
			}
			bonusPoolInvestWinRecordVO.setUserId(item.getUserId());
			bonusPoolInvestWinRecordVO.setNickName(user.getNickName());
			bonusPoolInvestWinRecordVO.setHeadUrl(user.getHeadUrl());
			bonusPoolInvestWinRecordVO.setRepayAmount(item.getRepayAmount());
			return bonusPoolInvestWinRecordVO;
		}).filter(Func::isNotEmpty).collect(Collectors.toList());
	}

}
