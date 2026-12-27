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

import cn.hutool.crypto.SecureUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springblade.activity.cache.GameCacheManager;
import org.springblade.activity.model.game.dto.GameResultDTO;
import org.springblade.activity.model.game.dto.GameSignDTO;
import org.springblade.activity.model.game.vo.GamePrizeVO;
import org.springblade.activity.model.game.vo.GameScoreVO;
import org.springblade.activity.model.game.vo.RewardInfo;
import org.springblade.activity.model.vo.GameInfoVO;
import org.springblade.activity.service.IGameActivityPrizeService;
import org.springblade.activity.service.IGameActivityRecordService;
import org.springblade.activity.service.IGameActivityService;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.utils.Arithmetic;
import org.springblade.common.utils.Prize;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.tuple.KeyPair;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.RsaUtil;
import org.springblade.im.activity.entity.GameActivity;
import org.springblade.im.activity.entity.GameActivityRecord;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.mapper.GameActivityMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 遊戲活动 服务实现类
 *
 * @author BladeX
 * @since 2022-11-02
 */
@Slf4j
@Service
public class GameActivityServiceImpl extends ServiceImpl<GameActivityMapper, GameActivity> implements IGameActivityService {

	@Autowired
	private IGameActivityRecordService gameRechargeRecordService;

	@Autowired
	private GameCacheManager gameCacheManager;

	@Autowired
	private IFinanceClient financeClient;

	@Autowired
	private IGameActivityPrizeService gameActivityPrizeService;

	@Autowired
	private IGameActivityService gameActivityService;

	@Cacheable(cacheNames = "GameActivityListCache#86400", key = "'enable'")
	public List<GameActivity> enableGameActivityList(LocalDateTime now) {
		return this.lambdaQuery()
			.le(GameActivity::getStartTime, now)
			.ge(GameActivity::getEndTime, now)
			.eq(GameActivity::getStatus, IsEnable.enabled.getCode())
			.orderByAsc(GameActivity::getSort).list();
	}

	public GameActivity getActivity() {
		LocalDateTime now = LocalDateTime.now();
		List<GameActivity> gameActivities = enableGameActivityList(now);
		List<GameActivity> list = gameActivities.stream()
			.filter(item -> now.isAfter(item.getStartTime()) && now.isBefore(item.getEndTime()))
			.sorted(Comparator.comparing(GameActivity::getSort))
			.collect(Collectors.toList());
		int size = list.size();
		if (size == 0) {
			return null;
		}
		// 遊戲下標
		Integer thirdGameActivityWorkPlan = gameCacheManager.getGameActivityWorkPlan();
		GameActivity gameActivity;
		// 若是下標大於當前遊戲數量 从第一个开始
		if (thirdGameActivityWorkPlan > size) {
			gameActivity = list.get(0);
		} else {
			gameActivity = list.get(thirdGameActivityWorkPlan - 1);
		}
		return gameActivity;
	}

	@Override
	public GameInfoVO enableGameActivity(Long userId) {
		GameActivity gameActivity = getActivity();
		if (Func.isEmpty(gameActivity)) {
			return new GameInfoVO().setStatus(IsEnable.notEnabled.getCode());
		}
		boolean existLotteryRecordByDay = gameRechargeRecordService.isExistLotteryRecordByDay(userId, gameActivity.getId(), gameActivity.getGameCount());
		if (existLotteryRecordByDay) {
			return new GameInfoVO().setStatus(IsEnable.notEnabled.getCode());
		}
		// 生成加密公鑰
		KeyPair keyPair = gameCacheManager.generateSignatureKey(userId);
		return new GameInfoVO()
			.setTimestamp(System.currentTimeMillis() / 1000)
			.setStatus(IsEnable.enabled.getCode())
			.setGameId(gameActivity.getId())
			.setTitle(gameActivity.getTitle())
			.setCover(gameActivity.getCover())
			.setGameUrl(gameActivity.getGameUrl())
			.setPkey(keyPair.getPublicBase64());
	}

	/**
	 * 處理中獎
	 *
	 * @author Tyd
	 * @date 2022-11-01 14:52
	 */
	@Override
	@RedisLock(value = "GameLotteryLock", param = "#userId")
	public Result<GamePrizeVO> lottery(Long userId, GameResultDTO resultDTO) {
		GameActivity activity = gameActivityService.getGameActivity(resultDTO.getGameId());
		if (Func.isEmpty(activity)) {
			return Result.fail("活動不存在或已下架");
		}
		boolean existLotteryRecordByDay = gameRechargeRecordService.isExistLotteryRecordByDay(userId, activity.getId(), activity.getGameCount());
		if (existLotteryRecordByDay) {
			log.info("用户:{}已领奖", userId);
			return Result.fail("用户已领奖");
		}
		Integer score = resultDTO.getScore();
		GameScoreVO gameScoreVO = getPrize(score, activity.getPrizeRule());
		Long prizeId = gameScoreVO.getPrizeId();
		if (prizeId == 0) {
			log.info("用户:{}分數未達到===={}", userId, score);
		}
		RewardInfo lottery = lottery(prizeId);
		Integer currencyType = lottery.getCurrencyType();
		if (currencyType == -1) {
			log.info("用户:{}未抽到獎勵===={}", userId, score);
		}
		log.info("用户:{},分數:{},獲獎：{}, 數量：{}", userId, score, lottery.getCurrencyType(), lottery.getAmount());
		BigDecimal amount = gameActivityService.transaction(userId, resultDTO, activity, prizeId, lottery);
		gameCacheManager.delSignatureKey(userId);
		return Result.data(new GamePrizeVO(currencyType, amount));
	}

	@Override
	@GlobalTransactional
	public BigDecimal transaction(Long userId, GameResultDTO resultDTO, GameActivity activity, Long prizeId, RewardInfo lottery) {
		Integer currencyType = lottery.getCurrencyType();
		BigDecimal amount = lottery.getAmount();
		LocalDateTime now = LocalDateTime.now();
		Integer score = resultDTO.getScore();
		GameActivityRecord gameActivityRecord = new GameActivityRecord();
		gameActivityRecord.setUserId(userId);
		gameActivityRecord.setGameId(activity.getId());
		gameActivityRecord.setActivityName(activity.getTitle());
		gameActivityRecord.setPrizeId(prizeId);
		gameActivityRecord.setPrizeName(lottery.getPrizeName());
		gameActivityRecord.setCurrencyType(currencyType);
		gameActivityRecord.setScore(score);
		gameActivityRecord.setGameTime(resultDTO.getGameTime());
		gameActivityRecord.setAmount(amount);
		gameActivityRecord.setCreateTime(now);
		gameActivityRecord.setUpdateTime(now);
		gameRechargeRecordService.save(gameActivityRecord);
		if (amount.compareTo(BigDecimal.ZERO) > 0 && currencyType >= 0) {
			WalletAccountEnum walletAccount;
			//贈送貨幣類型
			switch (currencyType) {
				case 1:
					walletAccount = WalletAccountEnum.PT账户;
					break;
				case 2:
					walletAccount = WalletAccountEnum.钻石账户;
					break;
				default:
					walletAccount = WalletAccountEnum.普通账户;
			}
			JSONObject jsonObject = new JSONObject();
			jsonObject.put("gameName", activity.getTitle());
			jsonObject.put("gameScore", score);
			R<Long> singleTransaction = financeClient.singleTransaction(userId, userId, amount, activity.getTitle(), jsonObject.toJSONString(),  gameActivityRecord.getId().toString(), 1, walletAccount.getCode(), MoneyTypeEnum.遊戲贈送.getCode());
			if (!singleTransaction.isSuccess()) {
				throw new ServiceException(singleTransaction.getMsg());
			}
		}
		return amount;
	}

	public GameScoreVO getPrize(Integer score, String prizeRule) {
		List<GameScoreVO> gameScoreVOList = JSONArray.parseArray(prizeRule, GameScoreVO.class);
		return gameScoreVOList.stream().filter(item -> score >= item.getMinScore() && score <= item.getMaxScore()).findFirst().orElse(new GameScoreVO().setPrizeId(0L));
	}

	private RewardInfo lottery(Long prizeId) {
		RewardInfo rewardInfo = new RewardInfo().setAmount(BigDecimal.ZERO).setCurrencyType(-1).setPrizeName("未中獎").setProbability(BigDecimal.ZERO);
		if (prizeId == 0) {
			return rewardInfo;
		}
		List<RewardInfo> prizeList = gameActivityPrizeService.getPrizeReward(prizeId);
		if (prizeList == null || prizeList.size() == 0) {
			return rewardInfo;
		}
		// 得到各奖品的概率列表
		List<Prize> prizes = new ArrayList<>();
		for (int i = 0; i < prizeList.size(); i++) {
			RewardInfo info = prizeList.get(i);
			prizes.add(new Prize(i, info.getProbability().divide(new BigDecimal(100), 2, RoundingMode.DOWN), 1));
		}
		int index = Arithmetic.probabilityLottery(prizes);
		if (index >= 0) {
			rewardInfo = prizeList.get(index);
		}
		return rewardInfo;
	}

	@Override
	public boolean checkGameCount(Long userId, Long gameId) {
		GameActivity activity = gameActivityService.getGameActivity(gameId);
		if (Func.isEmpty(activity)) {
			return false;
		}
		return !gameRechargeRecordService.isExistLotteryRecordByDay(userId, activity.getId(), activity.getGameCount());
	}

	@Override
	@Cacheable(cacheNames = "GameActivityCache#86400", key = "#gameId")
	public GameActivity getGameActivity(Long gameId) {
		return this.getById(gameId);
	}

	@Override
	public GameResultDTO checkSignature(Long userId, GameSignDTO gameSignDTO) {
		try {
			String signatureKey = gameCacheManager.getSignatureKey(userId);
			if (Func.isBlank(signatureKey)) {
				log.error("用戶：{}秘鑰已過期", userId);
				return null;
			}
			String nonce = gameSignDTO.getNonce();
			Long requestTime = gameSignDTO.getTimestamp();
			String gameRequestCode = gameCacheManager.getGameRequestCode(nonce, requestTime);
			if (Func.isNotBlank(gameRequestCode)) {
				log.error("用戶：{}重複請求", userId);
				return null;
			}
			long expiration = 600;
			long currentTime = System.currentTimeMillis() / 1000;
			if (Math.abs(currentTime - requestTime) > expiration) {
				log.error("用戶：{}簽名時間過期", userId);
				return null;
			}
			JSONObject jsonObject = JSONObject.parseObject(signatureKey);
			String aesKey = RsaUtil.decryptFromBase64(jsonObject.getString("privateKey"), gameSignDTO.getAesKey());
			String resultJson = SecureUtil.aes(aesKey.getBytes(StandardCharsets.UTF_8)).decryptStr(gameSignDTO.getSignature());
			gameCacheManager.setGameRequestCode(userId, nonce, requestTime);
			return JSON.parseObject(resultJson, GameResultDTO.class);
		} catch (Exception e) {
			log.error("用戶：{}解密異常：{}", userId, e.getMessage());
			return null;
		}
	}


	@Override
	@CacheEvict(cacheNames = "GameActivityListCache", key = "'enable'")
	public void updateGameActivityWorkPlan() {
		LocalDateTime now = LocalDateTime.now();
		List<GameActivity> gameActivities = enableGameActivityList(now);
		long count = gameActivities.stream()
			.filter(item -> now.isAfter(item.getStartTime()) && now.isBefore(item.getEndTime()))
			.count();
		// 遊戲下標
		int thirdGameActivityWorkPlan = gameCacheManager.getGameActivityWorkPlan();
		// 遊戲數量比下標大 則遞增
		if (count > thirdGameActivityWorkPlan) {
			gameCacheManager.incrGameActivityWorkPlan();
		}
		// 遊戲下標比數量大或相等 則重置
		if (thirdGameActivityWorkPlan >= count) {
			gameCacheManager.initGameActivityWorkPlan();
		}
	}

}
