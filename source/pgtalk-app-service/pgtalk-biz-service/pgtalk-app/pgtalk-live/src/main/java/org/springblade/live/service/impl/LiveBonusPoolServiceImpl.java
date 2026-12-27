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

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.live.LiveBonusPoolCacheManager;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.utils.Arithmetic;
import org.springblade.common.utils.Prize;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.dto.TransactionDTO;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.live.constant.AgoraConstant;
import org.springblade.im.live.dto.AgoraMessageDTO;
import org.springblade.im.live.entity.LiveBonusPool;
import org.springblade.im.live.entity.LiveBonusPoolInvestRecord;
import org.springblade.im.live.enums.LiveMessageType;
import org.springblade.im.live.vo.AgoraMessagePayload;
import org.springblade.im.mapper.LiveBonusPoolMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.cache.LiveWinAnnouncementCacheManager;
import org.springblade.live.config.agora.AgoraUtil;
import org.springblade.live.model.vo.BonusPoolLotteryVO;
import org.springblade.live.model.vo.BonusPoolPrizeVO;
import org.springblade.live.model.vo.BonusPoolVO;
import org.springblade.live.model.vo.LiveWinAnnouncementMsgVO;
import org.springblade.live.service.ILiveBonusPoolInvestRecordService;
import org.springblade.live.service.ILiveBonusPoolService;
import org.springblade.live.service.LiveRoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * 直播獎金池 服务实现类
 *
 * @author BladeX
 * @since 2022-11-14
 */
@Slf4j
@Service
public class LiveBonusPoolServiceImpl extends ServiceImpl<LiveBonusPoolMapper, LiveBonusPool> implements ILiveBonusPoolService {

	@Autowired
	private ILiveBonusPoolService liveBonusPoolService;
	@Autowired
	private LiveBonusPoolCacheManager liveBonusPoolCacheManager;
	@Autowired
	private IFinanceClient financeClient;
	@Autowired
	private ILiveBonusPoolInvestRecordService liveBonusPoolInvestRecordService;
	@Autowired
	private LiveRoomService liveRoomService;
	@Autowired
	private LiveWinAnnouncementCacheManager liveWinAnnouncementCacheManager;
	@Autowired
	private AgoraUtil agoraUtil;

	@Override
	@Cacheable(cacheNames = "LiveBonusPoolCache#86400", key = "'enable'")
	public LiveBonusPool getLiveBonusPool() {
		return this.lambdaQuery().eq(LiveBonusPool::getStatus, IsEnable.enabled.getCode()).one();
	}

	@Override
	public BonusPoolVO bonusPoolMoney() {
		LiveBonusPool liveBonusPool = liveBonusPoolService.getLiveBonusPool();
		if (Func.isEmpty(liveBonusPool)) {
			return new BonusPoolVO().setStatus(IsEnable.notEnabled.getCode());
		}
		BigDecimal liveBonusPoolMoney = liveBonusPoolCacheManager.getLiveBonusPoolMoney();
		return new BonusPoolVO().setStatus(IsEnable.enabled.getCode()).setTitle(liveBonusPool.getTitle()).setIcon(liveBonusPool.getIcon()).setBonus(liveBonusPoolMoney.add(liveBonusPool.getInitialMoney()));
	}

	@Override
	@RedisLock(value = "BonusPoolLock:", param = "#userId")
	public Result<BonusPoolLotteryVO> invest(Long userId, BigDecimal amount) {
		LiveBonusPool liveBonusPool = liveBonusPoolService.getLiveBonusPool();
		if (Func.isEmpty(liveBonusPool)) {
			return Result.createFail(TipConstant.ACTIVITY_NOT_START);
		}
		BigDecimal balance = financeClient.getBalance(userId, WalletAccountEnum.钻石账户).getData();
		if (amount.compareTo(balance) > 0) {
			return Result.getResponse(3, TipConstant.BALANCE_NOT_ENOUGH);
		}
		BigDecimal liveBonusPoolMoney = liveBonusPoolCacheManager.getLiveBonusPoolMoney();
		BigDecimal realMoney = liveBonusPoolMoney.add(amount);
		BonusPoolPrizeVO.Prize prize = liveBonusPoolService.lottery( liveBonusPool.getWinRule(), liveBonusPool.getLoseAnimation(), amount, realMoney);
		BigDecimal repayAmount = prize.getRepayAmount();
		return Result.data(liveBonusPoolService
			.transaction(liveBonusPool.getId(), userId, amount, liveBonusPool.getInitialMoney(), liveBonusPool.getTitle(), liveBonusPool.getLoseAnimation(), prize)
			.setDiamond(balance.subtract(amount).add(repayAmount)));
	}

	@Override
	@GlobalTransactional
	public BonusPoolLotteryVO transaction(Long id, Long userId, BigDecimal amount, BigDecimal initialMoney, String title, String loseAnimation, BonusPoolPrizeVO.Prize prize) {
		// 更新獎金池金額
		updateBonusPoolMoney(id, amount, true);
		BigDecimal repayAmount = prize.getRepayAmount();
		BigDecimal repayMultiple = prize.getRepayMultiple();
		Integer prizeType = prize.getPrizeType();
		String animation = prize.getAnimation();
		if (!updateBonusPoolMoney(id, prize.getRepayAmount(), false)) {
			repayAmount = BigDecimal.ZERO;
			repayMultiple = BigDecimal.ZERO;
			prizeType = -1;
			animation = loseAnimation;
		}
		LocalDateTime now = LocalDateTime.now();
		LiveBonusPoolInvestRecord liveBonusPoolInvestRecord = new LiveBonusPoolInvestRecord();
		liveBonusPoolInvestRecord.setUserId(userId);
		liveBonusPoolInvestRecord.setAmount(amount);
		liveBonusPoolInvestRecord.setPrizeType(prizeType);
		liveBonusPoolInvestRecord.setRepayAmount(repayAmount);
		liveBonusPoolInvestRecord.setRepayMultiple(repayMultiple);
		liveBonusPoolInvestRecord.setCreateTime(now);
		liveBonusPoolInvestRecord.setUpdateTime(now);
		liveBonusPoolInvestRecordService.save(liveBonusPoolInvestRecord);

		// 更新獎金池金額
		Long bonusPoolMoney = liveBonusPoolCacheManager.incrLiveBonusPoolMoney(amount.longValue());

		TransactionDTO transactionDTO = new TransactionDTO();
		transactionDTO.setUserId(userId);
		transactionDTO.setDestId(userId);
		transactionDTO.setAmount(amount);
		transactionDTO.setDestAmount(repayAmount);
		transactionDTO.setContent(title + "鑽石消費");
		transactionDTO.setRemark(title + "鑽石回饋");
		transactionDTO.setRecordId(liveBonusPoolInvestRecord.getId().toString());
		transactionDTO.setFromMoneyDirect(-1);
		transactionDTO.setFromMoneyType(MoneyTypeEnum.投入獎金池.getCode());
		transactionDTO.setFromWalletType(WalletAccountEnum.钻石账户.getCode());
		transactionDTO.setDestMoneyDirect(1);
		transactionDTO.setDestMoneyType(MoneyTypeEnum.獎金池回饋.getCode());
		transactionDTO.setDestWalletType(WalletAccountEnum.钻石账户.getCode());
		R transaction = financeClient.bonusPoolTransaction(transactionDTO);
		if (!transaction.isSuccess()) {
			throw new ServiceException(transaction.getMsg());
		}
		if (repayAmount.compareTo(BigDecimal.ZERO) > 0) {
			// 更新獎金池金額
			bonusPoolMoney = liveBonusPoolCacheManager.incrLiveBonusPoolMoney(-repayAmount.longValue());
		}
		BigDecimal poolMoney = new BigDecimal(bonusPoolMoney.toString()).add(initialMoney);
		if (prizeType == 1) {
			// 發送大獎通知
			sendBonusPoolWinNotice(userId, repayAmount, poolMoney);
		} else {
			// 發送獎金池獎金變更通知
			sendBonusPoolMoneyChangeNotice(userId, poolMoney);
		}
		return new BonusPoolLotteryVO().setPrizeType(prizeType).setRepayAmount(repayAmount).setAnimation(animation);
	}

	@Override
	public BonusPoolPrizeVO.Prize lottery(String winRule, String loseAnimation, BigDecimal amount, BigDecimal poolMoney) {
		List<BonusPoolPrizeVO> bonusPoolPrizeList = JSONArray.parseArray(winRule, BonusPoolPrizeVO.class);
		Optional<BonusPoolPrizeVO> prizeVO = bonusPoolPrizeList.stream()
			.filter(item -> poolMoney.intValue() >= item.getMinInterval() || poolMoney.intValue() > item.getMaxInterval()).max(Comparator.comparing(BonusPoolPrizeVO::getMaxInterval));
		BigDecimal repayMultiple = BigDecimal.ZERO, repayAmount = BigDecimal.ZERO;
		Integer prizeType = -1;
		String animation = loseAnimation;
		if (prizeVO.isPresent()) {
			BonusPoolPrizeVO bonusPoolPrizeVO = prizeVO.get();
			List<BonusPoolPrizeVO.Prize> list = bonusPoolPrizeVO.getPrize();
			List<Prize> probabilityList = new ArrayList<>();
			for (int i = 0; i < list.size(); i++) {
				BonusPoolPrizeVO.Prize prize = list.get(i);
				probabilityList.add(new Prize(i, prize.getProbability().divide(new BigDecimal(100), 4, RoundingMode.DOWN), 1));
			}
			int gameLottery = Arithmetic.probabilityLottery(probabilityList);
			if (gameLottery >= 0) {
				BonusPoolPrizeVO.Prize result = list.get(gameLottery);
				if (Func.isNotEmpty(result)) {
					prizeType = result.getPrizeType();
					animation = result.getAnimation();
					// 若是大贏家返回池子所有金額
					if (prizeType == 1) {
						repayAmount = poolMoney;
					} else {
						repayMultiple = result.getRepayMultiple();
						repayAmount = MoneyFormatUtils.mul(amount, repayMultiple, 0, BigDecimal.ROUND_DOWN);
					}
				}
			}
		}
		return new BonusPoolPrizeVO.Prize(prizeType, repayMultiple, BigDecimal.ZERO, animation, repayAmount);
	}

	/**
	 * 發送獎金池大獎通知
	 * @param userId
	 * @param repayAmount
	 */
	public void sendBonusPoolWinNotice(Long userId, BigDecimal repayAmount, BigDecimal bonusPoolMoney) {
		// 開播的主播
		List<Long> openLiveAnchorIds = liveRoomService.getOpenLiveAnchorIds();
		ImUser user = PGTalkUserCache.getImUser(userId);
		String prizeName = "大贏家";
		liveWinAnnouncementCacheManager.saveLiveWinAnnouncementMsg(new LiveWinAnnouncementMsgVO()
			.setUser(new LiveWinAnnouncementMsgVO.UserInfo(user.getId(), user.getNickName(), user.getHeadUrl()))
			.setBigPrize(true).setPrizeName(prizeName).setPrizeType(1).setWinTime(LocalDateTime.now()).setAmount(repayAmount)
		);
		try {
			String payload = Func.toJson(new AgoraMessagePayload()
				.setUserId(userId)
				.setUserName(user.getNickName())
				.setHeadUrl(user.getHeadUrl())
				.setType(LiveMessageType.BonusPoolWin.getMessageType())
				.setGiftName(prizeName)
				.setGiftPrice(MoneyFormatUtils.toString(repayAmount))
				.setMessage(MoneyFormatUtils.toString(bonusPoolMoney)));
			openLiveAnchorIds.forEach(item -> {
				AgoraMessageDTO agoraMessageDTO = new AgoraMessageDTO();
				agoraMessageDTO.setChannel_name(AgoraConstant.LIVE + item);
				agoraMessageDTO.setEnable_historical_messaging(true);
				agoraMessageDTO.setPayload(payload);
				agoraUtil.sendMessage(userId, agoraMessageDTO);
			});
		} catch (Exception e) {
			log.error("發送獎金池大獎通知異常：{}", e.getMessage(), e);
		}
	}

	public boolean updateBonusPoolMoney(Long id, BigDecimal amount, boolean isAdd) {
		return this.lambdaUpdate().eq(LiveBonusPool::getId, id)
			.setSql(isAdd, "bonus_pool_money = bonus_pool_money + " + amount)
			.setSql(!isAdd, "bonus_pool_money = bonus_pool_money - " + amount)
			.ge(!isAdd, LiveBonusPool::getBonusPoolMoney, amount)
			.update();
	}

	/**
	 * 發送獎金池金額變更消息
	 * @param userId
	 * @param bonusPoolMoney
	 */
	public void sendBonusPoolMoneyChangeNotice(Long userId, BigDecimal bonusPoolMoney) {
		// 開播的主播
		List<Long> openLiveAnchorIds = liveRoomService.getOpenLiveAnchorIds();
		ImUser user = PGTalkUserCache.getImUser(userId);
		String payload = Func.toJson(new AgoraMessagePayload()
			.setUserId(userId)
			.setUserName(user.getNickName())
			.setHeadUrl(user.getHeadUrl())
			.setType(LiveMessageType.BonusPoolMoneyChange.getMessageType())
			.setMessage(MoneyFormatUtils.toString(bonusPoolMoney)));
		openLiveAnchorIds.forEach(item -> {
			AgoraMessageDTO agoraMessageDTO = new AgoraMessageDTO();
			agoraMessageDTO.setChannel_name(AgoraConstant.LIVE + item);
			agoraMessageDTO.setEnable_historical_messaging(true);
			agoraMessageDTO.setPayload(payload);
			agoraUtil.sendMessage(userId, agoraMessageDTO);
		});
	}
}
