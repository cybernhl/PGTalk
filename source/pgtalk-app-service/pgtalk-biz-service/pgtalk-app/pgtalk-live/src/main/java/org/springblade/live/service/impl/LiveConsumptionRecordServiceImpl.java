package org.springblade.live.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.model.PgPage;
import org.springblade.common.model.dto.PageDTO;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.core.tool.utils.StringUtil;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.dto.TransactionDTO;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.live.dto.LeaderboardSearchDTO;
import org.springblade.im.live.entity.*;
import org.springblade.im.live.enums.*;
import org.springblade.im.live.vo.LeaderboardVO;
import org.springblade.im.live.vo.LiveActivityGiftUserVO;
import org.springblade.im.live.vo.LiveConsumptionRecordVO;
import org.springblade.im.mapper.LiveConsumptionRecordMapper;
import org.springblade.live.cache.LiveCacheManager;
import org.springblade.live.config.live.LiveConfig;
import org.springblade.live.model.dto.GiftRewardDTO;
import org.springblade.live.model.dto.LiveRecordDTO;
import org.springblade.live.service.LiveConsumptionRecordService;
import org.springblade.live.service.LiveGiftService;
import org.springblade.live.service.LiveRoomRecordService;
import org.springblade.live.service.LiveRoomService;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/**
 * <p>
 * 直播消费记录 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-01-16
 */
@Slf4j
@Service
public class LiveConsumptionRecordServiceImpl extends ServiceImpl<LiveConsumptionRecordMapper, LiveConsumptionRecord> implements LiveConsumptionRecordService {

    @Autowired
    private IFinanceClient financeClient;

    @Autowired
    private LiveGiftService liveGiftService;

    @Autowired
    private LiveRoomService liveRoomService;

    @Autowired
    private LiveRoomRecordService liveRoomRecordService;

    @Autowired
	private LiveCacheManager liveCacheManager;

    @Autowired
	private LiveConfig liveConfig;

    /**
     * 打赏
     *
     * @param giftReward
     * @return
     */
    @Override
	@GlobalTransactional
    public Result reward(GiftRewardDTO giftReward) {
		if (Func.isNull(giftReward.getLiveRecordId())) {
			return Result.createFail(TipConstant.ERROR);
		}
		Integer quantity = giftReward.getQuantity();
		if (Func.isNull(quantity)) {
			return Result.createFail(TipConstant.WRONG_QUANTITY);
		}
		if (quantity <= 0) {
			return Result.createFail(TipConstant.WRONG_QUANTITY);
		}
		LiveRoom anchorUser = liveRoomService.lambdaQuery().eq(LiveRoom::getUserId, giftReward.getAnchorId()).one();
		if (Func.isNull(anchorUser)) {
			return Result.createFail(TipConstant.LIVE_USER_NOT_SUBMIT);
		}
		if (anchorUser.getLiveStatus() == LiveStatus.FINISHED.getStatus()) {
			return Result.createFail(TipConstant.LIVE_IS_FINISHED);
		}
		LiveGift gift = liveGiftService.getGiftInfo(giftReward.getGiftId());
		if (Func.isNull(gift) || !IsEnable.isEnable(gift.getStatus())) {
			return Result.createFail(TipConstant.GIFT_DOES_NOT_EXIST);
		}
		int currencyType = giftReward.getCurrencyType();
		WalletAccountEnum walletAccountEnum = WalletAccountEnum.普通账户;
		if (currencyType == LiveCurrencyType.钻石.getCode()) {
			walletAccountEnum = WalletAccountEnum.钻石账户;
		}
		BigDecimal price = gift.getPrice();
		BigDecimal total = MoneyFormatUtils.mul(price, new BigDecimal(quantity.toString()), MoneyFormatUtils.MONEY_PRECISION);
		BigDecimal balance = financeClient.getBalance(giftReward.getUserId(),walletAccountEnum).getData();
		if (total.compareTo(balance) > 0) {
			return Result.getResponse(3, TipConstant.BALANCE_NOT_ENOUGH);
		}
		// 消费记录
		Long record = saveLiveConsumptionRecord(quantity, total, giftReward, gift);

		TransactionDTO transactionDTO = new TransactionDTO();
		transactionDTO.setUserId(giftReward.getUserId());
		transactionDTO.setDestId(giftReward.getAnchorId());
		transactionDTO.setAmount(total);
		transactionDTO.setContent(gift.getName());
		transactionDTO.setRecordId(record.toString());
		transactionDTO.setFromMoneyDirect(-1);
		transactionDTO.setFromMoneyType(MoneyTypeEnum.直播礼物打赏.getCode());
		transactionDTO.setFromWalletType(walletAccountEnum.getCode());
		transactionDTO.setDestMoneyDirect(1);
		transactionDTO.setDestMoneyType(MoneyTypeEnum.主播礼物收入.getCode());
		if (currencyType == LiveCurrencyType.钻石.getCode()) {
			transactionDTO.setDestWalletType(WalletAccountEnum.直播钻石账户.getCode());
		} else if (currencyType == LiveCurrencyType.PGP.getCode()) {
			transactionDTO.setDestWalletType(WalletAccountEnum.直播账户.getCode());
		}
		R transaction = financeClient.transaction(transactionDTO);
		if (!transaction.isSuccess()) {
			throw new ServiceException(transaction.getMsg());
		}
		// 成就值
		if (total.compareTo(BigDecimal.ZERO) > 0) {
			liveCacheManager.updateAchievementValue(giftReward.getAnchorId(), 0, getGiftAchievementValue(total));
			liveCacheManager.updateViewer(giftReward.getAnchorId(), giftReward.getUserId(), total.doubleValue());
		}
		// 用户剩余pgp
		return Result.createSuccessData(MoneyFormatUtils.sub(balance, total, MoneyFormatUtils.MONEY_PRECISION));
	}

	/**
	 * 计算礼物成就值
	 *
	 * @param total
	 * @return
	 */
	@Override
	public Long getGiftAchievementValue(BigDecimal total) {
		BigDecimal rewardBound = new BigDecimal(Func.toStr(liveConfig.getRewardBound()));
		BigDecimal number = MoneyFormatUtils.div8(total, rewardBound);
		return MoneyFormatUtils.mul(number, liveConfig.getGiftProportion(), 0, BigDecimal.ROUND_HALF_UP).longValue();
	}

    /**
     * 保存消费记录
     *
     * @param quantity
     * @param total
     * @param giftReward
     * @param liveGift
     * @return
     */
    private Long saveLiveConsumptionRecord(Integer quantity, BigDecimal total, GiftRewardDTO giftReward, LiveGift liveGift) {
        LiveConsumptionRecord consumptionRecord = new LiveConsumptionRecord();
        consumptionRecord.setUserId(giftReward.getUserId());
        consumptionRecord.setPrice(liveGift.getPrice());
        consumptionRecord.setTotal(total);
		consumptionRecord.setPayAmount(total);
        consumptionRecord.setConsumptionType(ConsumptionType.GIFT.getValue());
        consumptionRecord.setQuantity(quantity);
        consumptionRecord.setAnchorId(giftReward.getAnchorId());
        consumptionRecord.setGiftId(liveGift.getId());
        consumptionRecord.setLiveId(liveRoomRecordService.getLastLiveRoomRecordId(giftReward.getAnchorId()));
        consumptionRecord.setGiftName(liveGift.getName());
        consumptionRecord.setCreateTime(LocalDateTime.now());
        consumptionRecord.setUpdateTime(LocalDateTime.now());
        consumptionRecord.setCurrencyType(liveGift.getCurrencyType());
		consumptionRecord.setWithdrawStatus(DiamondWithdrawStatus.未结算.getCode());
        this.save(consumptionRecord);
        return consumptionRecord.getId();
    }

    /**
     * 统计主播总收益
     *
     * @param anchorId
     * @param consumptionType
     * @return
     */
    @Override
    public BigDecimal statisticsTotalIncome(Long anchorId, Long liveId, Integer consumptionType,Integer currencyType) {
        Map<String, Object> map = this.getMap(Wrappers.<LiveConsumptionRecord>query()
                .select("IFNULL(sum(total),0) as total ").lambda()
                .eq(Objects.nonNull(liveId), LiveConsumptionRecord::getLiveId, liveId)
                .eq(LiveConsumptionRecord::getAnchorId, anchorId)
                .eq(Objects.nonNull(consumptionType), LiveConsumptionRecord::getConsumptionType, consumptionType)
				.eq(Objects.nonNull(currencyType), LiveConsumptionRecord::getCurrencyType, currencyType));
        return new BigDecimal(map.get("total").toString());
    }

    @Override
    public Integer statisticsUserCount(Long anchorId, Long liveId) {
        Integer count = baseMapper.selectUserCount(anchorId, liveId, null, null);
        return count == null ? 0 : count;
    }

    @Override
    public Integer statisticsUserCount(Long anchorId, Long liveId, Long userId, Integer consumptionType) {
        Integer count = baseMapper.selectUserCount(anchorId, liveId, userId, consumptionType);
        return count == null ? 0 : count;
    }

    @Override
    public boolean saveEnterRoomConsumptionRecord(LiveRoomRecord liveRoomRecord, Long userId, BigDecimal payMoney) {
        LiveConsumptionRecord record = new LiveConsumptionRecord();
        record.setGiftId(0L);
        record.setGiftName("進入直播間");
        record.setAnchorId(liveRoomRecord.getUserId());
        record.setConsumptionType(ConsumptionType.ROOM_PAY.getValue());
        record.setPrice(payMoney);
        record.setQuantity(1);
        record.setTotal(payMoney);
        record.setPayAmount(payMoney);
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        record.setLiveId(liveRoomRecord.getId());
        record.setUserId(userId);
        record.setCurrencyType(LiveCurrencyType.钻石.getCode());
        return save(record);
    }

    @Override
    public BigDecimal statisticsSumEnterRoomByRecordId(long liveRecordId) {
        BigDecimal sum = baseMapper.selectSumByRecordId(liveRecordId, ConsumptionType.ROOM_PAY.getValue());
        return sum == null ? BigDecimal.ZERO : sum;
    }

    @Override
    public List<LiveConsumptionRecord> selectByLiveRecordList(Long userId, List<Long> liveRecordList, Integer consumptionType) {
        return baseMapper.selectByLiveRecordList(userId, liveRecordList, consumptionType);
    }

    @Override
    public LiveConsumptionRecord selectLiveConsumptionRecord(Long userId, Long recordId, Integer consumptionType) {
        return baseMapper.selectOne(new QueryWrapper<>(
                new LiveConsumptionRecord()
                        .setLiveId(recordId)
                        .setUserId(userId)
                        .setConsumptionType(ConsumptionType.ROOM_PAY.getValue())));
    }

    @Override
    public List<LiveConsumptionRecordVO> getConsumptionRecord(LiveRecordDTO liveRecordDTO) {
        IPage<LiveConsumptionRecordVO> page = new Page<>(liveRecordDTO.getPageNo(), liveRecordDTO.getPageSize());
        return baseMapper.selectLiveConsumptionRecord(page, liveRecordDTO.getLiveRecordId());
    }

	@Override
	public List<LeaderboardVO> liveLeaderboard(LeaderboardSearchDTO dto, boolean isIndex) {
		Integer searchType = Func.toInt(dto.getSearchType(), 1);
		LeaderboardSearchType leaderboardSearchType = LeaderboardSearchType.getEnumByCode(searchType);
		Date now = DateUtils.now();
		String startTime = "";
		String endTime = "";
		switch (leaderboardSearchType) {
			case DAY:
				String date = DateUtils.formatDate(now);
				startTime = date;
				endTime = date;
				break;
			case WEEK:
				String firstAndLastOfWeek = DateUtils.getFirstAndLastOfWeek(now, DateUtils.DATE_PATTERN);
				String[] week = Func.split(firstAndLastOfWeek, "_");
				startTime = week[0];
				endTime = week[1];
				break;
			case MONTH:
				String firstAndLastOfMonth = DateUtils.getFirstAndLastOfMonth(now, DateUtils.DATE_PATTERN);
				String[] month = Func.split(firstAndLastOfMonth, "_");
				startTime = month[0];
				endTime = month[1];
				break;
		}
		dto.setStartTime(startTime.concat(" 00:00:00"));
		dto.setEndTime(endTime.concat(" 23:59:59"));
		BigDecimal liveScale = new BigDecimal("0.0247");
		String value = ParamCache.getValue(SysConfigEnum.直播钻石提现比值.getCode());
		if (StringUtil.isNotBlank(value)) {
			liveScale = new BigDecimal(value);
		}
		dto.setLiveScale(liveScale);
		if (isIndex) {
			return baseMapper.getIndexLiveLeaderboard(dto);
		}
		return baseMapper.selectLiveLeaderboard(dto);
	}

	@Override
	public BigDecimal statisticsSumGiftMoneyByRecordId(Long liveRecordId, Integer currencyType) {

    	Map<Integer,BigDecimal> data = new HashMap<>();
		List<Map<String, Object>> list = baseMapper.selectSumConsumeByRecordId(liveRecordId, null);
		BigDecimal totalPgp = BigDecimal.ZERO;
		BigDecimal totalDiamond = BigDecimal.ZERO;
		for (Map<String,Object> map: list) {
			BigDecimal total = new BigDecimal(map.getOrDefault("total", BigDecimal.ZERO).toString());
			int currency = Integer.parseInt(map.getOrDefault("currencyType",0).toString());
			if (currency == LiveCurrencyType.钻石.getCode()) {
				totalDiamond = total;
			} else if (currency == LiveCurrencyType.PGP.getCode()) {
				totalPgp = total;
			}
			data.put(currency,total);
		}
		BigDecimal liveScale = new BigDecimal("0.0247");
		String value = ParamCache.getValue(SysConfigEnum.直播钻石提现比值.getCode());
		if (StringUtil.isNotBlank(value)) {
			liveScale = new BigDecimal(value);
		}
		if (currencyType == LiveCurrencyType.钻石.getCode()) {
			totalPgp = data.getOrDefault(LiveCurrencyType.PGP.getCode(),BigDecimal.ZERO);
			totalPgp = MoneyFormatUtils.div(totalPgp, liveScale,0);
		} else if (currencyType == LiveCurrencyType.PGP.getCode()) {
			totalDiamond = data.getOrDefault(LiveCurrencyType.钻石.getCode(),BigDecimal.ZERO);
			totalDiamond = MoneyFormatUtils.mul(totalDiamond, liveScale, 0);
		}
		return totalPgp.add(totalDiamond);
	}

	/**
	 * 最後開到大獎的記錄
	 */
	@Override
	public LiveConsumptionRecord lastLiveRandomBigPrizeRecord(Long randomGiftId, Long bigPrizeId) {
		return this.lambdaQuery().eq(LiveConsumptionRecord::getRandomGiftId, randomGiftId).eq(LiveConsumptionRecord::getGiftId, bigPrizeId).orderByDesc(LiveConsumptionRecord::getCreateTime).last("Limit 1").one();
	}

	@Override
	public Long saveRandomGiftConsumptionRecord(Long userId, Long anchorId, Long recordId, Long randomGiftId, BigDecimal payMoney, LiveGift gift) {
		LocalDateTime now = LocalDateTime.now();
		LiveConsumptionRecord record = new LiveConsumptionRecord();
		record.setGiftId(gift.getId());
		record.setGiftName(gift.getName());
		record.setAnchorId(anchorId);
		record.setConsumptionType(ConsumptionType.RANDOM_GIFT.getValue());
		record.setPrice(gift.getPrice());
		record.setQuantity(1);
		record.setTotal(gift.getPrice());
		record.setPayAmount(payMoney);
		record.setCreateTime(now);
		record.setUpdateTime(now);
		record.setLiveId(recordId);
		record.setUserId(userId);
		record.setCurrencyType(LiveCurrencyType.钻石.getCode());
		record.setRandomGiftId(randomGiftId);
		save(record);
		return record.getId();
	}

	@Override
	public Long saveActivityGiftConsumptionRecord(Long userId, Long anchorId, Long recordId, Long activityId, Long activityGiftId, BigDecimal payMoney, LiveGift gift) {
		LocalDateTime now = LocalDateTime.now();
		LiveConsumptionRecord record = new LiveConsumptionRecord();
		record.setGiftId(gift.getId());
		record.setGiftName(gift.getName());
		record.setAnchorId(anchorId);
		record.setConsumptionType(ConsumptionType.ACTIVITY_GIFT.getValue());
		record.setPrice(gift.getPrice());
		record.setQuantity(1);
		record.setTotal(gift.getPrice());
		record.setPayAmount(payMoney);
		record.setCreateTime(now);
		record.setUpdateTime(now);
		record.setLiveId(recordId);
		record.setUserId(userId);
		record.setCurrencyType(LiveCurrencyType.钻石.getCode());
		record.setRandomGiftId(activityGiftId);
		record.setActivityId(activityId);
		save(record);
		return record.getId();
	}

	@Override
	public PgPage<LiveActivityGiftUserVO> getActivityGiftLeaderboard(Long activity, LocalDateTime startTime, LocalDateTime endTime, PageDTO pageDTO) {
		Page<LiveActivityGiftUserVO> page = new Page<>(pageDTO.getPageNo(), pageDTO.getPageSize());
		return PgPage.of(page.setRecords(baseMapper.getActivityGiftLeaderboard(page, activity, startTime, endTime)));
	}
}
