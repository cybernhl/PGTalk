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
package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.activity.model.game.dto.GameResultDTO;
import org.springblade.activity.model.game.dto.GameSignDTO;
import org.springblade.activity.model.game.vo.GamePrizeVO;
import org.springblade.activity.model.game.vo.RewardInfo;
import org.springblade.activity.model.vo.GameInfoVO;
import org.springblade.common.utils.Result;
import org.springblade.im.activity.entity.GameActivity;

import java.math.BigDecimal;

/**
 * 遊戲活动 服务类
 *
 * @author BladeX
 * @since 2022-11-02
 */
public interface IGameActivityService extends IService<GameActivity> {

	GameInfoVO enableGameActivity(Long userId);

	Result<GamePrizeVO> lottery(Long userId, GameResultDTO resultDTO);

    BigDecimal transaction(Long userId, GameResultDTO resultDTO, GameActivity activity, Long prizeId, RewardInfo lottery);

    boolean checkGameCount(Long userId, Long gameId);

	GameActivity getGameActivity(Long gameId);

	GameResultDTO checkSignature(Long userId, GameSignDTO gameSignDTO);

	void updateGameActivityWorkPlan();
}
