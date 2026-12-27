package org.springblade.activity.service.impl;

import com.alibaba.nacos.common.utils.StringUtils;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.extern.slf4j.Slf4j;
import org.springblade.activity.cache.ActivityCacheManager;
import org.springblade.activity.enums.LotteryActivity;
import org.springblade.activity.model.dto.BuyLotteryCountDTO;
import org.springblade.activity.model.vo.ActivityMainVO;
import org.springblade.activity.service.*;
import org.springblade.common.utils.Arithmetic;
import org.springblade.im.common.tool.utils.LotteryUtil;
import org.springblade.common.utils.Prize;
import org.springblade.common.utils.RandomNameUtil;
import org.springblade.common.cache.user.TokenCacheManager;
import org.springblade.common.enums.IsEnable;
import org.springblade.common.enums.SysConfigEnum;
import org.springblade.common.utils.Result;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.redis.lock.LockType;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.support.Kv;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.*;
import org.springblade.im.activity.enums.PrizeEnum;
import org.springblade.im.activity.enums.PrizeTypeEnum;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.mapper.ActivityMapper;
import org.springblade.im.mapper.ActivityRecordMapper;
import org.springblade.im.mapper.UserActivityPrizeMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springblade.system.cache.ParamCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

/**
 * <p>
 * 活动 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Slf4j
@Service
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements ActivityService {

    @Autowired
    private UserActivityPrizeMapper userActivityPrizeMapper;

    @Autowired
    private ActivityRecordMapper activityRecordMapper;

    @Autowired
    private ActivityTimeService activityTimeService;

    @Autowired
    private ActivityRecordService activityRecordService;

    @Autowired
    private ActivityPrizeService activityPrizeService;

    @Autowired
    private UserActivityPrizeService userActivityPrizeService;

    @Autowired
    private IFinanceClient financeClient;


    @Autowired
    private ActivityBuyCountRecordService activityBuyCountRecordService;

    @Autowired
    private IAppUserClient appUserClient;

    @Autowired
    private ActivityCacheManager activityCacheManager;

    @Autowired
    private TokenCacheManager tokenCacheManager;

	@Autowired
	private TransactionTemplate transactionTemplate;

	@Autowired
	private ActivityService activityService;

	public Activity getActivity() {
		Date now = DateUtils.now();
		return this.lambdaQuery().le(Activity::getStartTime, now).ge(Activity::getEndTime, now).eq(Activity::getStatus, IsEnable.enabled.getCode()).last("Limit 1").one();
	}

    /**
     * 活动是否开启中
     *
     * @author Tyd
     * @date 2020/4/22 9:41
     */
    @Override
    public Result startActivity(Long userId) {
        Map<String, String> params = Maps.newHashMap();
        boolean isEnable = false;
        String logo = "";
        // 最近在开奖的活动
		Activity activity = getActivity();
		if (Func.isNotEmpty(activity)) {
            logo = activity.getLogo();
            if (activity.getActivityType() == 1) {
                Date now = DateUtils.now();
                Long lotteryNum = Optional.ofNullable(
                        activityRecordMapper.selectImActivityRecord(DateUtils.getStartTime(now), DateUtils.getEndTime(now), activity.getId(), userId))
                        .orElse(0L);
                if (lotteryNum == 0) {
                    isEnable = true;
                }
            } else {
                isEnable = true;
            }
        }
        params.put("isEnable", String.valueOf(isEnable));
        params.put("logo", logo);
        return Result.createSuccessData(params);
    }

    /**
     * 抽奖页面初始化
     *
     * @author Tyd
     * @date 2020/4/21 15:49
     */
    @Override
    public Result<ActivityMainVO> getMain(Long userId) {

        // 我的奖品列表
        List<UserActivityPrize> prizeList = userActivityPrizeMapper.selectByUserId(userId);

        // 抽奖记录列表
        List<ActivityRecord> activityRecordList = activityRecordMapper.selectByUserId(userId);

        ActivityMainVO activityMainVO = new ActivityMainVO();
        activityMainVO.setPrizeList(prizeList);
        activityMainVO.setActivityRecordList(activityRecordList);
        activityMainVO.setLottery(0L);
        activityMainVO.setNumber(0L);
        activityMainVO.setLimit(new BigDecimal(1000));

        // 当前时间
        Date now = new Date();

        // 最近在开奖的活动
		Activity activity = getActivity();
        if (Func.isNotEmpty(activity)) {

            BigDecimal consumptionAmount = activityCacheManager.getConsumptionAmount(userId);

            activityMainVO.setSuffice(activity.getLotteryLimit().compareTo(consumptionAmount) <= 0);

            // 获取当前是否开奖时间
            ActivityTime imActivityTime = activityTimeService.checkActivityTime(activity.getId());

            if (Objects.nonNull(imActivityTime)) {

                // 剩余时间
                String timeLeft = DateUtils.calculateTheTimeDifference(imActivityTime.getEndTime(), now);

                // 初始化抽奖次数
                Long lotteryCount = initLotteryCount(activity, imActivityTime, userId);
                activityMainVO.setLottery(lotteryCount);
                activityMainVO.setTimeLeft(timeLeft);
            }
            // 参与人数
            Long number = activityRecordMapper.selectNumberByActivityId(activity.getId());
            activityMainVO.setNumber(number);
            activityMainVO.setActivityID(activity.getId());
            activityMainVO.setLimit(activity.getLotteryLimit());
            activityMainVO.setWinningNotice(winningNotice(activity.getId()));
            activityMainVO.setEnableBuy(activity.getEnableBuyCount());
            activityMainVO.setPrice(MoneyFormatUtils.toString(activity.getPrice()));
        }

        return Result.createSuccessData(activityMainVO);
    }

    /**
     * 抽奖
     *
     * @author Tyd
     * @date 2020/4/21 19:21
     */
    @Override
    public Result lottery(Long userId) {
		// 最近在开奖的活动
		Activity activity = getActivity();
		if (Func.isEmpty(activity)) {
			return Result.createFail(TipConstant.NOT_ACTIVITY);
		}
		if (LotteryActivity.過年活動2022.getCode() == activity.getActivityType()) {
			return activityService.handlingPTRedEnvelopeActivity(userId, activity);
		} else if (LotteryActivity.過年活動2021.getCode() == activity.getActivityType()){
			return handlingPGPRedEnvelopeActivity(userId, activity);
		} else {
			return handlingLotteryActivity(userId, activity);
		}
    }

    /**
     * 处理新春红包
     *
     * @author Tyd
     * @date 2021-01-07 10:01
     */
    public Result handlingPGPRedEnvelopeActivity(Long userId, Activity activity) {
        final Long activityId = activity.getId();
		// 抽奖次数
		Date now = DateUtils.now();
		Long lotteryNum = Optional.ofNullable(
			activityRecordMapper.selectImActivityRecord(DateUtils.getStartTime(now), DateUtils.getEndTime(now), activity.getId(), userId))
			.orElse(0L);
		if (lotteryNum > 0) {
			return Result.createFail(TipConstant.NOT_LOTTERY_COUNT);
		}
		// 执行抽奖
		ActivityPrize activityPrize = performLotteryByRedEnvelope(activityId);

		Integer prize = PrizeEnum.谢谢参与.getCode();

		Double amount = 0D;

		if (Objects.nonNull(activityPrize)) {

			prize = activityPrize.getPrize();

			if (prize > 0) {

				// 扣除库存
				activityPrize.setRemainNum(activityPrize.getRemainNum() - 1);
				activityPrizeService.updateById(activityPrize);

				if (PrizeEnum.isRedPackage(prize)) {
					// 处理红包
					amount = handlingRedEnvelopes(userId, activityPrize);
				} else {
					amount = activityPrize.getMaxNum();
					// 记录中奖
					userActivityPrizeService.saveUserActivityPrize(userId, prize, activityPrize.getMaxNum().intValue());
				}
			}
		}
		if (!PrizeEnum.isRedPackage(prize)) {
			// 保存抽奖记录
			activityRecordService.saveActivityRecord(userId, activityId, prize, amount);
		}
		// 刷新奖品
		refreshReward(activityId);
		Map<String, Object> result = Maps.newHashMap();
		result.put("prize", prize);
		result.put("isShowDetail", activity.getIsShowDetail());
		result.put("activityId", activity.getId());
		result.put("amount", MoneyFormatUtils.toString(MoneyFormatUtils.toBigDecimal(amount)));
		return Result.createSuccessData(result);

	}

    /**
     * 刷新奖品
     * @param activityId
     */
    public void refreshReward(Long activityId) {
        Integer remaining = activityPrizeService.numberOfPrizesRemaining(activityId);
        if (remaining == 0) {
            activityPrizeService.refreshReward(activityId);
        }
    }

    /**
     * 处理抽奖活动
     * @param userId
     * @param imActivity
     * @return
     */
    public Result handlingLotteryActivity(Long userId, Activity imActivity) {
        final Long activityId = imActivity.getId();
		// 获取当前是否开奖时间
		ActivityTime imActivityTime = activityTimeService.checkActivityTime(activityId);

		if (Objects.isNull(imActivityTime)) {
			return Result.createFail(TipConstant.ACTIVITY_NOT_START);
		}

		// 抽奖次数
		Long lotteryNum = initLotteryCount(imActivity, imActivityTime, userId);

		if (lotteryNum == 0) {
			return Result.createFail(TipConstant.NOT_LOTTERY_COUNT);
		}

		// 执行抽奖
		ActivityPrize imActivityPrize = performALottery(activityId, false);

		Integer prize = PrizeEnum.谢谢参与.getCode();

		Double amount = 0D;

		if (Objects.nonNull(imActivityPrize)) {

			prize = imActivityPrize.getPrize();

			if (prize > 0) {

				// 扣除库存
				imActivityPrize.setRemainNum(imActivityPrize.getRemainNum() - 1);
				activityPrizeService.updateById(imActivityPrize);

				if (PrizeEnum.isRedPackage(prize)) {
					// 处理红包
					amount = handlingRedEnvelopes(userId, imActivityPrize);
				} else {
					amount = imActivityPrize.getMaxNum();
					// 记录中奖
					userActivityPrizeService.saveUserActivityPrize(userId, prize, imActivityPrize.getMaxNum().intValue());
				}
			}
		}

		if (!PrizeEnum.isRedPackage(prize)) {
			// 保存抽奖记录
			activityRecordService.saveActivityRecord(userId, activityId, prize, amount);
		}
		Map<String, Object> result = Maps.newHashMap();
		result.put("prize", prize);
		result.put("isShowDetail", imActivity.getIsShowDetail());
		result.put("activityId", imActivity.getId());
		result.put("amount", amount);
		return Result.createSuccessData(result);

    }

    /**
     * 初始化抽奖次数
     *
     * @author Tyd
     * @date 2020/4/26 16:39
     */
    private Long initLotteryCount(Activity imActivity, ActivityTime imActivityTime, Long userId) {

        Long number = 0L;

        BigDecimal consumptionAmount = activityCacheManager.getConsumptionAmount(userId);

        if (imActivity.getLotteryLimit().compareTo(consumptionAmount) > 0) {
            return number;
        }

        // 抽奖次数
        Integer lotteryNumber = imActivity.getCount();

        LocalTime start = LocalTime.parse(imActivityTime.getStartTime());

        LocalTime end = LocalTime.parse(imActivityTime.getEndTime());

        LocalDate date = DateUtils.toDate(DateUtils.now());

        LocalDateTime startTime = LocalDateTime.of(date, start);

        LocalDateTime endTime = LocalDateTime.of(date, end);

        Long buyCount = activityRecordMapper.selectBuyCountRecord(DateUtils.toDate(startTime), DateUtils.toDate(endTime), imActivity.getId(), userId);
        Long count = activityRecordMapper.selectImActivityRecord(DateUtils.toDate(startTime), DateUtils.toDate(endTime), imActivity.getId(), userId);

        // 抽奖次数 + 够买次数 = 总次数
        Long resultCount = lotteryNumber + buyCount;

        if (count < resultCount) {
            number = resultCount - count;
        }

        return number;
    }

    /**
     * 中奖通知
     *
     * @author Tyd
     * @date 2020/6/2 10:23
     */
    public List<String> winningNotice(Long activityId) {

        // 抽奖记录列表

        List<Map<String, Object>> activityRecordList = activityRecordMapper.selectActivityRecordList(activityId);

        List<String> winningNotice = Lists.newLinkedList();

        for (Map<String, Object> imActivityRecord : activityRecordList) {
            String nickName = imActivityRecord.get("nickName").toString();
            nickName = nickName.substring(0, 1) + "**";
            Integer drawResult = Integer.parseInt(imActivityRecord.get("draw_result").toString());
            Double amount = Double.parseDouble(imActivityRecord.get("amount").toString());
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("恭喜 ");
            stringBuilder.append(nickName);
            stringBuilder.append("獲得 ");
            if (PrizeEnum.isRedPackage(drawResult)) {
                stringBuilder.append(amount);
                stringBuilder.append("PGP");
            } else {
                stringBuilder.append(PrizeEnum.getValue(drawResult));
                stringBuilder.append("x");
                stringBuilder.append(Math.round(amount));
            }
            winningNotice.add(stringBuilder.toString());
        }

        int limit = 20;

        int size = winningNotice.size();

        if (size < limit) {

            Random rand = new Random();

            for (int i = 0; i < limit - size; i++) {
                StringBuilder stringBuilder = new StringBuilder();
                stringBuilder.append("恭喜 ");
                stringBuilder.append(RandomNameUtil.randomName(true));
                stringBuilder.append("獲得 ");
                Integer code = rand.nextInt(14) + 1;
                if (PrizeEnum.isRedPackage(code)) {
                    double result = rand.nextInt(20) + rand.nextDouble();
                    stringBuilder.append(String.format("%.2f", result));
                    stringBuilder.append(" PGP");
                } else {
                    stringBuilder.append(PrizeEnum.getValue(code));
                    stringBuilder.append("x1");
                }
                winningNotice.add(stringBuilder.toString());
            }
        }
        return winningNotice;
    }

    /**
     * 抽奖
     *
     * @author Tyd
     * @date 2020/4/21 19:21
     */
    private ActivityPrize performALottery(Long activityId, boolean guaranteed) {
        List<ActivityPrize> prizeList = activityPrizeService.getPrizeList(activityId);
        if (prizeList == null || prizeList.size() == 0) {
            return null;
        }
        // 得到各奖品的概率列表
        List<Double> originalRates = new ArrayList<Double>(prizeList.size());
        for (int i = 0; i < prizeList.size(); i++) {
            Integer remainNum = prizeList.get(i).getRemainNum();
            if (remainNum == null) {
                remainNum = 0;
            }
            double probability = prizeList.get(i).getProbability().divide(new BigDecimal(100), 2, BigDecimal.ROUND_DOWN).doubleValue();
            // 剩余数量为零，需使它不能被抽到
            if (remainNum <= 0) {
                probability = 0;
            }
            originalRates.add(probability);
        }
        int index = LotteryUtil.lottery(originalRates);
        ActivityPrize activityPrize = null;
        if (index >= 0) {
            activityPrize = prizeList.get(index);
        }
		if (index < 0 && guaranteed) {
			// 若是需要保底 沒抽中時返回概率最高的獎品
			activityPrize = prizeList.stream().filter(item -> item.getRemainNum() > 0).findFirst().orElse(null);
		}
        return activityPrize;
    }

    private ActivityPrize performLotteryByRedEnvelope(Long activityId) {
        List<ActivityPrize> prizeList = activityPrizeService.getPrizeList(activityId);
        if (prizeList == null || prizeList.size() == 0) {
            return null;
        }
        Map<Integer, ActivityPrize> prizeMap = Maps.newHashMap();
        // 得到各奖品的概率列表
        List<Prize> quantity = new ArrayList<Prize>(prizeList.size());
        for (int i = 0; i < prizeList.size(); i++) {
            ActivityPrize prize = prizeList.get(i);
            Integer remainNum = prize.getRemainNum();
            if (remainNum == 0) {
                continue;
            }
            quantity.add(new Prize(i, remainNum));
            prizeMap.put(i, prize);
        }
        int index = Arithmetic.lottery(quantity);
        ActivityPrize activityPrize = null;
        if (index >= 0) {
            activityPrize = prizeMap.get(index);
        }
        return activityPrize;
    }

    /**
     * 处理红包
     *
     * @author Tyd
     * @date 2020/6/3 11:08
     */
	@Override
	@GlobalTransactional
	public Double handlingRedEnvelopes(Long userId, ActivityPrize prize) {
        if (!PrizeEnum.isRedPackage(prize.getPrize())) {
            return 0D;
        }
        if (!PrizeTypeEnum.isRedPackage(prize.getType())) {
            return 0D;
        }
		Double minNum = prize.getMinNum();
		Double maxNum = prize.getMaxNum();
		BigDecimal result = BigDecimal.ZERO;
		int moneyType = MoneyTypeEnum.活动红包.getCode();
		int walletAccount = WalletAccountEnum.普通账户.getCode();
		String content = "";
		switch (prize.getType()) {
            case 1:
                Random rand = new Random();
                Double value = rand.nextDouble() * (maxNum-minNum) + minNum;
                result = new BigDecimal(value).setScale(2, BigDecimal.ROUND_HALF_DOWN);
				content = PrizeEnum.PGP活動红包.getValue();
                break;
            case 3:
                result = MoneyFormatUtils.toBigDecimal(maxNum);
				if (PrizeEnum.PT过年红包.getCode().equals(prize.getPrize())) {
					moneyType = MoneyTypeEnum.PT过年红包.getCode();
					walletAccount = WalletAccountEnum.PT账户.getCode();
					content = PrizeEnum.PT过年红包.getValue();
				} else if (PrizeEnum.鑽石活動红包.getCode().equals(prize.getPrize())) {
					moneyType = MoneyTypeEnum.鑽石活動紅包.getCode();
					walletAccount = WalletAccountEnum.钻石账户.getCode();
					content = PrizeEnum.鑽石活動红包.getValue();
				} else {
					moneyType = MoneyTypeEnum.PGP过年红包.getCode();
					content = PrizeEnum.PGP过年红包.getValue();
				}
                break;
        }
        if (BigDecimal.ZERO.compareTo(result) == 0) {
            return 0D;
        }
		// 保存抽奖记录
		Long record = activityRecordService.saveActivityRecord(userId, prize.getActivityId(), prize.getPrize(), result.doubleValue());
		R singleTransaction = financeClient.singleTransaction(userId, userId, result, content, record.toString(), 1, walletAccount, moneyType);
		if (!singleTransaction.isSuccess()) {
			log.error("活动奖励发放失败==={}", singleTransaction.getMsg());
			throw new ServiceException(singleTransaction.getMsg());
		}
        return result.doubleValue();
    }

    /**
     * 获取活动页面
     *
     * @author Tyd
     * @date 2020-09-04 15:44
     */
    @Override
    public Result activityPage(Long userId) {
        String token = tokenCacheManager.getAppToken(String.valueOf(userId));
        String gameUrl = ParamCache.getValue(SysConfigEnum.游戏抽奖页面.getCode());
        if (Func.isBlank(gameUrl)) {
            return Result.createFail("配置失敗");
        }
        Map<String, Object> info = new HashMap<>();
        info.put("gameUrl", gameUrl.concat(token));
        return Result.createSuccessData(info);
    }

    /**
     * 购买抽奖次数
     *
     * @author Tyd
     * @date 2020/6/2 14:43
     */
    @Override
    @GlobalTransactional
    public Result buyLotteryCount(BuyLotteryCountDTO dto) {

        final Long userId = dto.getUserId();

		Long activityID = dto.getActivityID();

		Activity imActivity = getById(activityID);

		if (Objects.isNull(imActivity)) {
			return Result.createFail(TipConstant.NOT_ACTIVITY);
		}

		// 获取当前是否开奖时间
		ActivityTime imActivityTime = activityTimeService.checkActivityTime(imActivity.getId());

		if (Objects.isNull(imActivityTime)) {
			return Result.createFail(TipConstant.ACTIVITY_NOT_START);
		}

		R validatePayPwd = appUserClient.validatePayPwd(userId, dto.getPassword());
		if (!validatePayPwd.isSuccess()) {
			return Result.getResponse(validatePayPwd.getCode(), Kv.create().set("info", validatePayPwd.getMsg()));
		}

		Result checkBuyCount = checkBuyCount(userId, imActivity, imActivityTime);

		if (checkBuyCount.getCode() != 1) {
			return checkBuyCount;
		}

		BigDecimal balance = financeClient.getBalance(userId).getData();

		BigDecimal price = imActivity.getPrice();

		if (balance.compareTo(price) < 0) {
			return Result.createFail(TipConstant.BALANCE_NOT_ENOUGH);
		}

		R<Long> singleTransaction = financeClient.singleTransaction(userId, userId, price, "購買抽獎次數", "", -1, WalletAccountEnum.PT账户.getCode(), MoneyTypeEnum.购买抽奖次数.getCode());
		if (!singleTransaction.isSuccess()) {
			throw new ServiceException(singleTransaction.getMsg());
		}

		// 保存抽奖次数购买记录
		activityBuyCountRecordService.saveActivityBuyCountRecord(userId, activityID, "", price, singleTransaction.getData().toString(), 1);

		return Result.createSimpleSuccess("购买成功");
    }

    /**
     * 校验购买次数
     *
     * @author Tyd
     * @date 2020/6/3 10:59
     */
    private Result checkBuyCount(Long userId, Activity imActivity, ActivityTime imActivityTime) {

        Integer enableBuyCount = imActivity.getEnableBuyCount();

        if (enableBuyCount == 0) {
            return Result.createFail(TipConstant.UNABLE_BUY_LOTTERY_COUNT);
        }

        LocalTime start = LocalTime.parse(imActivityTime.getStartTime());

        LocalTime end = LocalTime.parse(imActivityTime.getEndTime());

        LocalDate date = DateUtils.toDate(DateUtils.now());

        LocalDateTime startTime = LocalDateTime.of(date, start);

        LocalDateTime endTime = LocalDateTime.of(date, end);

        Long count = activityBuyCountRecordService.getActivityBuyCountRecordCount(DateUtils.toDate(startTime), DateUtils.toDate(endTime), imActivity.getId(), userId);

        if (count >= imActivity.getBuyCount()) {
            return Result.createFail(TipConstant.MAX_BUY_COUNT);
        }
        return Result.createSimpleSuccess(TipConstant.SUCCESS);
    }

	/**
	 * 处理PT新春红包
	 *
	 * @author Tyd
	 * @date 2021-01-07 10:01
	 */
	@Override
	@RedisLock(value = "PTRedEnvelopeActivityLock:", param = "#activity.id", type = LockType.REENTRANT)
	public Result handlingPTRedEnvelopeActivity(Long userId, Activity activity) {
		Long activityId = activity.getId();
		ImUser user = PGTalkUserCache.getImUser(userId);
		if (!StringUtils.startsWith(user.getMobile(), "+886")) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}
		// 获取当前是否开奖时间
		ActivityTime activityTime = activityTimeService.checkActivityTime(activityId);
		if (Objects.isNull(activityTime)) {
			return Result.createFail(TipConstant.ACTIVITY_NOT_START);
		}
		// 抽奖次数
		Date now = DateUtils.now();
		Long lotteryNum = Optional.ofNullable(
				activityRecordMapper.selectImActivityRecord(DateUtils.getStartTime(now), DateUtils.getEndTime(now), activity.getId(), userId))
			.orElse(0L);
		if (lotteryNum > 0) {
			return Result.createFail(TipConstant.NOT_LOTTERY_COUNT);
		}
		Integer redEnvelopeActivityReward = activityCacheManager.getRedEnvelopeActivityReward(activityId);
		if (redEnvelopeActivityReward >= activity.getMoneyLimit()) {
			return Result.createFail(TipConstant.NOT_OPEN);
		}
		ActivityPrize activityPrize = performALottery(activityId, true);
		Map<String, Object> result = transactionTemplate.execute(transactionStatus -> {
			// 执行抽奖
			Integer prize = PrizeEnum.谢谢参与.getCode();
			Double amount = 0D;
			if (Objects.nonNull(activityPrize)) {
				prize = activityPrize.getPrize();
				if (prize > 0) {
					// 扣除库存
					activityPrize.setRemainNum(activityPrize.getRemainNum() - 1);
					activityPrizeService.updateById(activityPrize);
					if (PrizeEnum.isRedPackage(prize)) {
						// 处理红包
						amount = activityService.handlingRedEnvelopes(userId, activityPrize);
					} else {
						amount = activityPrize.getMaxNum();
						// 记录中奖
						userActivityPrizeService.saveUserActivityPrize(userId, prize, activityPrize.getMaxNum().intValue());
					}
				}
			}
			if (!PrizeEnum.isRedPackage(prize)) {
				// 保存抽奖记录
				activityRecordService.saveActivityRecord(userId, activityId, prize, amount);
			} else {
				Long reward = activityCacheManager.updateRedEnvelopeActivityReward(activityId, amount.intValue());
				if (reward >= activity.getMoneyLimit()) {
					activity.setStatus(0);
					activityService.updateById(activity);
				}
			}
			Map<String, Object> map = Maps.newHashMap();
			map.put("prize", prize);
			map.put("isShowDetail", activity.getIsShowDetail());
			map.put("activityId", activity.getId());
			map.put("amount", MoneyFormatUtils.toString(MoneyFormatUtils.toBigDecimal(amount)));
			return map;
		});
		return Result.createSuccessData(result);
	}

}
