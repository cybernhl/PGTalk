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

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.cache.live.LiveActivityGiftCacheManager;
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
import org.springblade.core.tool.utils.BeanUtil;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.finance.dto.TransactionDTO;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.live.entity.LiveActivity;
import org.springblade.im.live.entity.LiveActivityGift;
import org.springblade.im.live.entity.LiveGift;
import org.springblade.im.live.entity.LiveRandomGiftPrize;
import org.springblade.im.live.vo.LiveActivityGiftUserVO;
import org.springblade.im.mapper.LiveActivityMapper;
import org.springblade.live.cache.LiveAnchorCacheManager;
import org.springblade.live.cache.LiveCacheManager;
import org.springblade.live.model.dto.GiftRewardDTO;
import org.springblade.live.model.vo.*;
import org.springblade.live.service.ILiveActivityGiftService;
import org.springblade.live.service.ILiveActivityService;
import org.springblade.live.service.LiveConsumptionRecordService;
import org.springblade.live.service.LiveGiftService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

/**
 * 直播榜單活動 服务实现类
 *
 * @author BladeX
 * @since 2022-12-16
 */
@Slf4j
@Service
public class LiveActivityServiceImpl extends ServiceImpl<LiveActivityMapper, LiveActivity> implements ILiveActivityService {

    @Autowired
    private ILiveActivityService liveActivityService;
    @Autowired
    private ILiveActivityGiftService liveActivityGiftService;
    @Autowired
    private LiveAnchorCacheManager liveAnchorCacheManager;
    @Autowired
    private IFinanceClient financeClient;
    @Autowired
    private LiveConsumptionRecordService liveConsumptionRecordService;
    @Autowired
    private LiveActivityGiftCacheManager liveActivityGiftCacheManager;
    @Autowired
    private LiveGiftService liveGiftService;
    @Autowired
    private LiveCacheManager liveCacheManager;

    @Override
    @Cacheable(value = "LiveActivityCache#86400", key = "#activityId")
    public LiveActivity getLiveActivity(Long activityId) {
        return this.getById(activityId);
    }

    @Override
    public LiveActivityDetailVO getLiveActivityPageDetail(Long activityId) {
        LocalDateTime now = LocalDateTime.now();
        return Optional.ofNullable(liveActivityService.getLiveActivity(activityId))
                .map(item -> LiveActivityDetailVO.of(item, now))
                .orElse(new LiveActivityDetailVO());
    }

    @Override
    @Cacheable(value = "LiveActivityListCache#86400", key = "'enable'")
    public List<LiveActivity> getLiveActivityList(LocalDateTime now) {
        return this.lambdaQuery()
                .eq(LiveActivity::getStatus, IsEnable.enabled.getCode()).le(LiveActivity::getStartTime, now).ge(LiveActivity::getEndTime, now)
                .orderByAsc(LiveActivity::getSort, LiveActivity::getCreateTime).list();
    }

    @Override
    public List<LiveActivityInfoVO> getLiveActivityList() {
        LocalDateTime now = LocalDateTime.now();
        List<LiveActivity> list = liveActivityService.getLiveActivityList(now);
        return list.stream()
                .filter(item -> now.isAfter(item.getStartTime()) && now.isBefore(item.getEndTime()))
                .map(item -> LiveActivityInfoVO.of(item).setGifts(liveActivityGiftService.getLiveActivityGiftList(item.getId())))
                .collect(Collectors.toList());
    }

    @Override
    public List<LiveActivityFloatInfoVO> getLiveActivityFloatList() {
        LocalDateTime now = LocalDateTime.now();
        List<LiveActivity> list = liveActivityService.getLiveActivityList(now);
        return list.stream()
                .filter(item -> now.isAfter(item.getStartTime()) && now.isBefore(item.getEndTime()))
                .map(item -> LiveActivityFloatInfoVO.of(item, now))
                .collect(Collectors.toList());
    }

    @Override
    @RedisLock(value = "ActivityGiftLock:", param = "#userId")
    public Result buyGift(Long userId, GiftRewardDTO giftReward) {
        Long anchorId = giftReward.getAnchorId();
        StartLiveInfoVO liveAnchorRecord = liveAnchorCacheManager.getLiveAnchorRecord(anchorId);
        if (Func.isEmpty(liveAnchorRecord)) {
            return Result.createFail(TipConstant.LIVE_IS_FINISHED);
        }
        if (!liveAnchorRecord.getLiveRecordId().equals(giftReward.getLiveRecordId())) {
            return Result.createFail(TipConstant.LIVE_IS_FINISHED);
        }
        LiveActivityGift gift = liveActivityGiftService.getLiveActivityGift(giftReward.getGiftId());
        if (Func.isEmpty(gift)) {
            return Result.createFail(TipConstant.GIFT_DOES_NOT_EXIST);
        }
        BigDecimal price = gift.getPrice();
        BigDecimal balance = financeClient.getBalance(userId, WalletAccountEnum.钻石账户).getData();
        if (price.compareTo(balance) > 0) {
            return Result.getResponse(3, TipConstant.BALANCE_NOT_ENOUGH);
        }
        String giftSetting = gift.getGiftSetting();
        LiveGift liveGift;
        Long randomGiftId;
        if (gift.getGiftType() == 0) {
            randomGiftId = 0L;
            liveGift = JSON.parseObject(giftSetting, LiveGift.class);
            liveGift.setId(gift.getId());
            liveGift.setName(gift.getName());
            liveGift.setPrice(gift.getPrice());
            liveGift.setIcon(gift.getIcon());
        } else {
            randomGiftId = gift.getId();
            // 抽獎
            LotteryResultVO lotteryResult = liveActivityService.lottery(gift.getId(), giftSetting);
            if (lotteryResult.getPrizeId() == 0) {
                return Result.createFail(TipConstant.GIFT_DOES_NOT_EXIST);
            }
            // 查詢禮物
			LiveActivityGift liveActivityGift = liveActivityGiftService.getLiveActivityGift(lotteryResult.getPrizeId());
			if (Func.isEmpty(liveActivityGift)) {
				return Result.createFail(TipConstant.GIFT_DOES_NOT_EXIST);
			}
			giftSetting = liveActivityGift.getGiftSetting();
			liveGift = JSON.parseObject(giftSetting, LiveGift.class);
			liveGift.setId(liveActivityGift.getId());
			liveGift.setName(liveActivityGift.getName());
			liveGift.setPrice(liveActivityGift.getPrice());
			liveGift.setIcon(liveActivityGift.getIcon());
		}
		if (Func.isEmpty(liveGift)) {
            return Result.createFail(TipConstant.GIFT_DOES_NOT_EXIST);
        }
        BigDecimal prizePrice = liveActivityService.transaction(userId, giftReward.getLiveRecordId(), anchorId, randomGiftId, gift, price, liveGift);
        // 成就值
        if (prizePrice.compareTo(BigDecimal.ZERO) > 0) {
            liveCacheManager.updateAchievementValue(giftReward.getAnchorId(), 0, liveConsumptionRecordService.getGiftAchievementValue(prizePrice));
            liveCacheManager.updateViewer(giftReward.getAnchorId(), giftReward.getUserId(), prizePrice.doubleValue());
        }
        return Result.data(new GiftLotteryVO().setGift(BeanUtil.copy(liveGift, GiftVO.class)).setDiamond(balance.subtract(price)));
    }

    @Override
    @RedisLock(value = "ActivityGiftLotteryLock:", param = "#giftId", type = LockType.REENTRANT)
    public LotteryResultVO lottery(Long giftId, String giftSetting) {
        List<LiveRandomGiftPrize> liveRandomGiftPrizeList = JSON.parseArray(giftSetting, LiveRandomGiftPrize.class);
        // 初始數據
        Map<Long, Integer> initPrizeNum = new HashMap<>();
        // 保底數據
        Map<Long, Integer> thresholdNum = new HashMap<>();
        // 已抽獎數據
        Map<Long, Integer> lotteryRecord = liveActivityGiftCacheManager.getAllLiveActivityGiftPrizeLotteryRecord(giftId);
        log.info("活動禮物：{}, 抽獎記錄===={}", giftId, Func.toJson(lotteryRecord));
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
        log.info("活動禮物：{}, 剩餘數量===={}", giftId, Func.toJson(surplusNum));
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
        log.info("活動禮物：{}, 抽獎結果===={}", giftId, prizeId);
        if (prize > 0) {
            // 抽獎記錄
            liveActivityGiftCacheManager.saveLiveActivityGiftPrizeLotteryRecord(giftId, prizeId);
        }
        if (surplus - 1 == 0) {
            // 重置
            liveActivityGiftCacheManager.delLiveActivityGiftPrizeLotteryRecord(giftId);
        }
        return new LotteryResultVO(prizeId, prizeId == bigPrize);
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
    @GlobalTransactional
    public BigDecimal transaction(Long userId, Long liveRecordId, Long anchorId, Long randomGiftId, LiveActivityGift gift, BigDecimal price, LiveGift prize) {
        // 保存消費記錄
        Long recordId = liveConsumptionRecordService.saveActivityGiftConsumptionRecord(userId, anchorId, liveRecordId, gift.getActivityId(), randomGiftId, price, prize);
        TransactionDTO transactionDTO = new TransactionDTO();
        transactionDTO.setUserId(userId);
        transactionDTO.setDestId(anchorId);
        transactionDTO.setAmount(price);
        BigDecimal prizePrice = prize.getPrice();
        transactionDTO.setDestAmount(prizePrice);
        transactionDTO.setContent(gift.getName() + "鑽石消費");
        transactionDTO.setRemark(prize.getName());
        transactionDTO.setRecordId(recordId.toString());
        transactionDTO.setFromMoneyDirect(-1);
        transactionDTO.setFromMoneyType(MoneyTypeEnum.購買活動禮物.getCode());
        transactionDTO.setFromWalletType(WalletAccountEnum.钻石账户.getCode());
        transactionDTO.setDestMoneyDirect(1);
        transactionDTO.setDestMoneyType(MoneyTypeEnum.活動禮物收入.getCode());
        transactionDTO.setDestWalletType(WalletAccountEnum.直播钻石账户.getCode());
        R transaction = financeClient.transaction(transactionDTO);
        if (!transaction.isSuccess()) {
            throw new ServiceException(transaction.getMsg());
        }
        return prizePrice;
    }

    @Override
    public PgPage<LiveActivityGiftUserVO> getActivityGiftLeaderboard(Long activityId, PageDTO page) {
        LiveActivity activity = liveActivityService.getLiveActivity(activityId);
        return Optional.ofNullable(activity).map(item -> liveConsumptionRecordService.getActivityGiftLeaderboard(activityId, item.getStartTime(), item.getEndTime(), page)).orElse(new PgPage<>());
    }
}
