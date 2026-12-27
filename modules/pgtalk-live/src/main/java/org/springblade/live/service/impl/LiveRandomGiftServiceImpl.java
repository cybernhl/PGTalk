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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.live.LiveRandomGiftCacheManager;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Arithmetic;
import org.springblade.common.utils.Prize;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.dto.TransactionDTO;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.live.constant.AgoraConstant;
import org.springblade.im.live.dto.AgoraMessageDTO;
import org.springblade.im.live.entity.LiveConsumptionRecord;
import org.springblade.im.live.entity.LiveGift;
import org.springblade.im.live.entity.LiveRandomGift;
import org.springblade.im.live.entity.LiveRandomGiftPrize;
import org.springblade.im.live.enums.LiveMessageType;
import org.springblade.im.live.vo.AgoraMessagePayload;
import org.springblade.im.mapper.LiveRandomGiftMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.live.cache.LiveAnchorCacheManager;
import org.springblade.live.cache.LiveCacheManager;
import org.springblade.live.cache.LiveWinAnnouncementCacheManager;
import org.springblade.live.config.agora.AgoraUtil;
import org.springblade.live.model.dto.GiftRewardDTO;
import org.springblade.live.model.vo.*;
import org.springblade.live.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * 直播隨機禮物 服务实现类
 *
 * @author BladeX
 * @since 2022-11-07
 */
@Slf4j
@Service
public class LiveRandomGiftServiceImpl extends ServiceImpl<LiveRandomGiftMapper, LiveRandomGift> implements ILiveRandomGiftService {

	@Autowired
	private ILiveRandomGiftPrizeService liveRandomGiftPrizeService;
	@Autowired
	private LiveConsumptionRecordService liveConsumptionRecordService;
	@Autowired
	private LiveAnchorCacheManager liveAnchorCacheManager;
	@Autowired
	private IFinanceClient financeClient;
	@Autowired
	private LiveRandomGiftCacheManager liveRandomGiftCacheManager;
	@Autowired
	private LiveGiftService liveGiftService;
	@Autowired
	private LiveRoomService liveRoomService;
	@Autowired
	private AgoraUtil agoraUtil;
	@Autowired
	private ILiveRandomGiftService liveRandomGiftService;
	@Autowired
	private LiveWinAnnouncementCacheManager liveWinAnnouncementCacheManager;
	@Autowired
	private LiveCacheManager liveCacheManager;

	@Override
	public PgPage<RandomGiftListVO> getLiveRandomGiftList(PageDTO pageDTO) {
		Page<LiveRandomGift> page = this.lambdaQuery().eq(LiveRandomGift::getStatus, IsEnable.enabled.getCode())
			.orderByAsc(LiveRandomGift::getSort)
			.orderByDesc(LiveRandomGift::getId)
			.page(new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize()));
		List<LiveRandomGift> records = page.getRecords();
		long nowTime = DateUtils.now().getTime();
		List<RandomGiftListVO> list = records.parallelStream().map(item -> {
			RandomGiftListVO randomGiftListVO = new RandomGiftListVO();
			randomGiftListVO.setId(item.getId());
			randomGiftListVO.setName(item.getName());
			randomGiftListVO.setIcon(item.getIcon());
			randomGiftListVO.setPrice(item.getPrice());
			randomGiftListVO.setSort(item.getSort());
			// 大獎的數據
			RandomGiftListVO.BigPrizeInfo liveRandomGiftBigPrize = liveRandomGiftPrizeService.getLiveRandomGiftBigPrize(item.getId());
			if (Func.isEmpty(liveRandomGiftBigPrize)) {
				return randomGiftListVO;
			}
			randomGiftListVO.setBigPrize(liveRandomGiftBigPrize);
			// 抽到大獎信息
			LiveConsumptionRecord liveConsumptionRecord = liveConsumptionRecordService.lastLiveRandomBigPrizeRecord(item.getId(), liveRandomGiftBigPrize.getPrizeId());
			if (Func.isEmpty(liveConsumptionRecord)) {
				return randomGiftListVO;
			}
			// 中獎用戶
			ImUser user = PGTalkUserCache.getImUser(liveConsumptionRecord.getUserId());
			// 中獎主播
			ImUser anchor = PGTalkUserCache.getImUser(liveConsumptionRecord.getAnchorId());
			if (Func.isEmpty(user) || Func.isEmpty(anchor)) {
				return randomGiftListVO;
			}
			randomGiftListVO.setLastWinUser(new RandomGiftListVO.UserInfo(user.getId(), user.getNickName(), user.getHeadUrl()));
			randomGiftListVO.setLastWinAnchor(new RandomGiftListVO.UserInfo(anchor.getId(), anchor.getNickName(), anchor.getHeadUrl()));
			long winTime = liveConsumptionRecord.getCreateTime().toInstant(ZoneOffset.ofHours(8)).toEpochMilli();
			randomGiftListVO.setLastWinTime(nowTime - winTime);
			return randomGiftListVO;
		}).sorted(Comparator.comparing(RandomGiftListVO::getSort).thenComparing(RandomGiftListVO::getId)).collect(Collectors.toList());
		return PgPage.of(new Page<RandomGiftListVO>(pageDTO.getPageNo(), pageDTO.getPageSize()).setRecords(list));
	}

	@Override
	@RedisLock(value = "RandomGiftLock:", param = "#userId")
	public Result<GiftLotteryVO> lottery(Long userId, GiftRewardDTO giftReward) {
		Long anchorId = giftReward.getAnchorId();
		StartLiveInfoVO liveAnchorRecord = liveAnchorCacheManager.getLiveAnchorRecord(anchorId);
		if (Func.isEmpty(liveAnchorRecord)) {
			return Result.createFail(TipConstant.LIVE_IS_FINISHED);
		}
		if (!liveAnchorRecord.getLiveRecordId().equals(giftReward.getLiveRecordId())) {
			return Result.createFail(TipConstant.LIVE_IS_FINISHED);
		}
		LiveRandomGift gift = liveRandomGiftService.getLiveRandomGift(giftReward.getGiftId());
		if (Func.isEmpty(gift)) {
			return Result.createFail(TipConstant.GIFT_DOES_NOT_EXIST);
		}
		BigDecimal price = gift.getPrice();
		BigDecimal balance = financeClient.getBalance(userId, WalletAccountEnum.钻石账户).getData();
		if (price.compareTo(balance) > 0) {
			return Result.getResponse(3, TipConstant.BALANCE_NOT_ENOUGH);
		}
		// 抽獎
		LotteryResultVO lotteryResult = liveRandomGiftService.lottery(gift.getId());
		if (lotteryResult.getPrizeId() == 0) {
			return Result.createFail(TipConstant.GIFT_DOES_NOT_EXIST);
		}
		// 查詢禮物
		LiveGift prize = liveGiftService.getGiftInfo(lotteryResult.getPrizeId());
		if (Func.isEmpty(prize)) {
			return Result.createFail(TipConstant.GIFT_DOES_NOT_EXIST);
		}
		BigDecimal prizePrice = liveRandomGiftService.transaction(userId, giftReward, anchorId, gift, price, prize);
		// 發送中大獎通知
		if (lotteryResult.getBigPrize()) {
			sendRandomGiftWinNotice(userId, anchorId, prize);
		}
		// 成就值
		if (prizePrice.compareTo(BigDecimal.ZERO) > 0) {
			liveCacheManager.updateAchievementValue(giftReward.getAnchorId(), 0, liveConsumptionRecordService.getGiftAchievementValue(prizePrice));
			liveCacheManager.updateViewer(giftReward.getAnchorId(), giftReward.getUserId(), prizePrice.doubleValue());
		}
		return Result.data(new GiftLotteryVO().setBigPrize(lotteryResult.getBigPrize()).setGift(BeanUtil.copy(prize, GiftVO.class)).setDiamond(balance.subtract(price)));
	}

	@Override
	@GlobalTransactional
	public BigDecimal transaction(Long userId, GiftRewardDTO giftReward, Long anchorId, LiveRandomGift gift, BigDecimal price, LiveGift prize) {
		// 保存消費記錄
		Long recordId = liveConsumptionRecordService.saveRandomGiftConsumptionRecord(userId, anchorId, giftReward.getLiveRecordId(), gift.getId(), gift.getPrice(), prize);
		TransactionDTO transactionDTO = new TransactionDTO();
		transactionDTO.setUserId(userId);
		transactionDTO.setDestId(anchorId);
		transactionDTO.setAmount(price);
		BigDecimal prizePrice = prize.getPrice();
		transactionDTO.setDestAmount(prizePrice);
		transactionDTO.setContent(gift.getName());
		transactionDTO.setRemark(prize.getName());
		transactionDTO.setRecordId(recordId.toString());
		transactionDTO.setFromMoneyDirect(-1);
		transactionDTO.setFromMoneyType(MoneyTypeEnum.購買隨機禮物.getCode());
		transactionDTO.setFromWalletType(WalletAccountEnum.钻石账户.getCode());
		transactionDTO.setDestMoneyDirect(1);
		transactionDTO.setDestMoneyType(MoneyTypeEnum.隨機禮物收入.getCode());
		transactionDTO.setDestWalletType(WalletAccountEnum.直播钻石账户.getCode());
		R transaction = financeClient.transaction(transactionDTO);
		if (!transaction.isSuccess()) {
			throw new ServiceException(transaction.getMsg());
		}
		return prizePrice;
	}

	/**
	 * 到達保底門檻
	 * @param thresholdNum
	 * @param lotteryRecord
	 * @return
	 */
	private boolean checkThreshold(Map<Long, Integer> thresholdNum, Map<Long, Integer> lotteryRecord) {
		boolean checkThreshold = true;
		for (Map.Entry<Long, Integer> entry : thresholdNum.entrySet()) {
			Integer count = lotteryRecord.getOrDefault(entry.getKey(), 0);
			if (count - entry.getValue() >= 0) {
				continue;
			}
			checkThreshold = false;
		}
		return checkThreshold;
	}

	@Override
	@RedisLock(value = "RandomGiftLotteryLock:", param = "#giftId", type = LockType.REENTRANT)
	public LotteryResultVO lottery(Long giftId) {
		List<LiveRandomGiftPrize> liveRandomGiftPrizeList = liveRandomGiftPrizeService.getLiveRandomGiftPrizeList(giftId);
		// 初始數據
		Map<Long, Integer> initPrizeNum = new HashMap<>();
		// 保底數據
		Map<Long, Integer> thresholdNum = new HashMap<>();
		// 已抽獎數據
		Map<Long, Integer> lotteryRecord = liveRandomGiftCacheManager.getAllLiveRandomGiftPrizeLotteryRecord(giftId);
		log.info("隨機禮物：{}, 抽獎記錄===={}", giftId, Func.toJson(lotteryRecord));
		// 大獎
		AtomicReference<Long> bigPrizeId = new AtomicReference<>(0L);
		liveRandomGiftPrizeList.forEach(item -> {
			initPrizeNum.put(item.getPrizeId(), item.getAmount());
			thresholdNum.put(item.getPrizeId(), item.getThreshold());
			if (item.getBigPrize() == 1) {
				bigPrizeId.set(item.getPrizeId());
			}
		});
		boolean checkThreshold = checkThreshold(thresholdNum, lotteryRecord);
		// 計算剩餘數量
		Map<Long, Integer> surplusNum = new HashMap<>(lotteryRecord);
		initPrizeNum.forEach((key, value) -> surplusNum.merge(key, value, (v1,v2) -> v2 - v1));
		log.info("隨機禮物：{}, 剩餘數量===={}", giftId, Func.toJson(surplusNum));
		// 轉換抽獎實體
		List<Prize> quantity = new ArrayList<>(surplusNum.size());
		int surplus = 0;
		Long bigPrize = bigPrizeId.get();
		for (Map.Entry<Long, Integer> entry : surplusNum.entrySet()) {
			Long key = entry.getKey();
			Integer value = entry.getValue();
			// 累計剩餘數量
			surplus += value;
			// 大獎需判斷是否到達門檻
			if (key.equals(bigPrize)) {
				if (!checkThreshold) {
					continue;
				}
			}
			// 剩餘數量大於0
			if (value > 0) {
				quantity.add(new Prize(key.intValue(), value));
			}
		}
		int prize = Arithmetic.lottery(quantity);
		long prizeId = Func.toLong(prize);
		log.info("隨機禮物：{}, 抽獎結果===={}", giftId, prizeId);
		if (prize > 0) {
			// 抽獎記錄
			liveRandomGiftCacheManager.saveLiveRandomGiftPrizeLotteryRecord(giftId, prizeId);
		}
		if (surplus - 1 == 0) {
			// 重置
			liveRandomGiftCacheManager.delLiveRandomGiftPrizeLotteryRecord(giftId);
		}
		return new LotteryResultVO(prizeId, prizeId == bigPrize);
	}

	@Override
	@Cacheable(cacheNames = "LiveRandomGiftCache#86400", key = "#giftId")
	public LiveRandomGift getLiveRandomGift(Long giftId) {
		return this.lambdaQuery().eq(LiveRandomGift::getId, giftId).eq(LiveRandomGift::getStatus, IsEnable.enabled.getCode()).one();
	}

	public void sendRandomGiftWinNotice(Long userId, Long anchorId, LiveGift prize) {
		// 開播的主播
		List<Long> openLiveAnchorIds = liveRoomService.getOpenLiveAnchorIds();
		ImUser user = PGTalkUserCache.getImUser(userId);
		ImUser anchor = PGTalkUserCache.getImUser(anchorId);
		String content = Func.toJson(Kv.create()
			.set("anchorId", anchorId)
			.set("anchorName", anchor.getNickName())
			.set("anchorAvatar", anchor.getHeadUrl())
		);

		liveWinAnnouncementCacheManager.saveLiveWinAnnouncementMsg(new LiveWinAnnouncementMsgVO()
			.setUser(new LiveWinAnnouncementMsgVO.UserInfo(user.getId(), user.getNickName(), user.getHeadUrl()))
			.setAnchor(new LiveWinAnnouncementMsgVO.UserInfo(anchor.getId(), anchor.getNickName(), anchor.getHeadUrl()))
			.setBigPrize(true).setPrizeName(prize.getName()).setPrizeType(0).setWinTime(LocalDateTime.now())
		);

		String payload = Func.toJson(new AgoraMessagePayload()
			.setUserId(userId)
			.setUserName(user.getNickName())
			.setHeadUrl(user.getHeadUrl())
			.setType(LiveMessageType.RandomGiftWin.getMessageType())
			.setGiftName(prize.getName())
			.setGiftId(prize.getId().toString())
			.setGiftPrice(MoneyFormatUtils.toString(prize.getPrice()))
			.setGitType(Func.toInt(prize.getGiftType()))
			.setNum(1)
			.setGitUrl(prize.getAnimation())
			.setMessage(content));
		openLiveAnchorIds.forEach(item -> {
			AgoraMessageDTO agoraMessageDTO = new AgoraMessageDTO();
			agoraMessageDTO.setChannel_name(AgoraConstant.LIVE + item);
			agoraMessageDTO.setEnable_historical_messaging(true);
			agoraMessageDTO.setPayload(payload);
			agoraUtil.sendMessage(userId, agoraMessageDTO);
		});
	}
}
