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
import org.springblade.im.live.entity.LiveBonusPoolInvestAmount;
import org.springblade.im.mapper.LiveBonusPoolInvestAmountMapper;
import org.springblade.live.model.vo.BonusPoolInvestAmountInfoVO;
import org.springblade.live.service.ILiveBonusPoolInvestAmountService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 獎金池投入數量 服务实现类
 *
 * @author BladeX
 * @since 2022-11-14
 */
@Service
public class LiveBonusPoolInvestAmountServiceImpl extends ServiceImpl<LiveBonusPoolInvestAmountMapper, LiveBonusPoolInvestAmount> implements ILiveBonusPoolInvestAmountService {

	@Override
	@Cacheable(cacheNames = "LiveBonusPoolInvestAmountCache#86400", key = "'list'")
	public List<BonusPoolInvestAmountInfoVO> getLiveBonusPoolInvestAmountList() {
		List<LiveBonusPoolInvestAmount> records = this.lambdaQuery().eq(LiveBonusPoolInvestAmount::getStatus, IsEnable.enabled.getCode()).orderByAsc(LiveBonusPoolInvestAmount::getSort).list();
		return records.parallelStream().map(item -> {
			BonusPoolInvestAmountInfoVO bonusPoolInvestAmountInfoVO = new BonusPoolInvestAmountInfoVO();
			bonusPoolInvestAmountInfoVO.setAmount(item.getAmount());
			bonusPoolInvestAmountInfoVO.setIcon(item.getIcon());
			return bonusPoolInvestAmountInfoVO;
		}).collect(Collectors.toList());
	}
}
