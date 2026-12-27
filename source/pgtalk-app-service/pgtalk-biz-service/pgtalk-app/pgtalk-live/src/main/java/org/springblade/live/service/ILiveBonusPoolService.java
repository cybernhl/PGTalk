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
package org.springblade.live.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.live.entity.LiveBonusPool;
import org.springblade.live.model.vo.BonusPoolLotteryVO;
import org.springblade.live.model.vo.BonusPoolPrizeVO;
import org.springblade.live.model.vo.BonusPoolVO;

import java.math.BigDecimal;

/**
 * 直播獎金池 服务类
 *
 * @author BladeX
 * @since 2022-11-14
 */
public interface ILiveBonusPoolService extends IService<LiveBonusPool> {


	/**
	 * 直播獎金池
	 * @return
	 */
    LiveBonusPool getLiveBonusPool();

	/**
	 * 獎金池金額
	 * @return
	 */
	BonusPoolVO bonusPoolMoney();

	Result<BonusPoolLotteryVO> invest(Long userId, BigDecimal amount);

	BonusPoolLotteryVO transaction(Long id, Long userId, BigDecimal amount, BigDecimal initialMoney, String title, String loseAnimation, BonusPoolPrizeVO.Prize prize);

	BonusPoolPrizeVO.Prize lottery(String winRule, String loseAnimation, BigDecimal amount, BigDecimal poolMoney);
}
