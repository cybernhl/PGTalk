package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.joda.time.DateTime;
import org.springblade.activity.model.constants.RecommendActivityConstants;
import org.springblade.activity.model.dto.RecommendActivitySearchDTO;
import org.springblade.activity.service.RecommendActivityStatisticsService;
import org.springblade.common.utils.Result;
import org.springblade.core.redis.lock.RedisLock;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.RecommendActivityStatistics;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.mapper.RecommendActivityStatisticsMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Objects;

/**
 * <p>
 * 推荐活动統計 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-01
 */
@Service
public class RecommendActivityStatisticsServiceImpl extends ServiceImpl<RecommendActivityStatisticsMapper, RecommendActivityStatistics> implements RecommendActivityStatisticsService {

    @Autowired
    private IAppUserClient appUserClient;

    public RecommendActivityStatistics getRecommendActivityStatistics(Long userId) {
        String now = DateTime.now().toString(DateUtils.DATE_PATTERN);
        return this.lambdaQuery().eq(RecommendActivityStatistics::getUserId, userId).apply("DATE_FORMAT(create_time,'%Y-%m-%d')={0}", now).one();
    }

    public RecommendActivityStatistics getRecommendActivityStatistics(Long userId, Date date) {
        return this.lambdaQuery().eq(RecommendActivityStatistics::getUserId, userId).apply("DATE_FORMAT(create_time,'%Y-%m-%d')={0}", DateUtils.format(date)).one();
    }

    /**
     * 累計回饋
     * @param userId
     * @param level
     * @param amount
     */
    @Override
	@RedisLock(value = "RecommendedActivityStatisticsLock:", param = "#userId")
    public void processingRecommendedActivityStatistics(Long userId, Integer level, BigDecimal amount) {
		RecommendActivityStatistics recommendActivityStatistics = getRecommendActivityStatistics(userId);
		if (Objects.isNull(recommendActivityStatistics)) {
			recommendActivityStatistics = new RecommendActivityStatistics();
			recommendActivityStatistics.setOneRecommendNum(0);
			recommendActivityStatistics.setTwoRecommendNum(0);
			recommendActivityStatistics.setThirdRecommendNum(0);
			recommendActivityStatistics.setUserId(userId);
			recommendActivityStatistics.setCreateTime(DateUtils.now());
			recommendActivityStatistics.setOneGiveBackAmount(BigDecimal.ZERO);
			recommendActivityStatistics.setTwoGiveBackAmount(BigDecimal.ZERO);
			recommendActivityStatistics.setThirdGiveBackAmount(BigDecimal.ZERO);
			recommendActivityStatistics.setGiveBackTotal(BigDecimal.ZERO);
		}
		if (RecommendActivityConstants.ONE == level) {
			recommendActivityStatistics.setOneGiveBackAmount(amount.add(recommendActivityStatistics.getOneGiveBackAmount()));
		} else if (RecommendActivityConstants.TWO == level) {
			recommendActivityStatistics.setTwoGiveBackAmount(amount.add(recommendActivityStatistics.getTwoGiveBackAmount()));
		} else if (RecommendActivityConstants.THIRD == level) {
			recommendActivityStatistics.setThirdGiveBackAmount(amount.add(recommendActivityStatistics.getThirdGiveBackAmount()));
		}
		recommendActivityStatistics.setGiveBackTotal(amount.add(recommendActivityStatistics.getGiveBackTotal()));
		recommendActivityStatistics.setUpdateTime(DateUtils.now());
		saveOrUpdate(recommendActivityStatistics);
	}

    /**
     * 累計推薦人數
     * @param userId
     * @param level
     * @param amount
     */
	@RedisLock(value = "RecommendedActivityStatisticsLock:", param = "#userId")
	public void processingRecommendedActivityStatistics(Long userId, Integer level, Integer amount, Date date) {
		RecommendActivityStatistics recommendActivityStatistics = getRecommendActivityStatistics(userId, date);
		if (Objects.isNull(recommendActivityStatistics)) {
			recommendActivityStatistics = new RecommendActivityStatistics();
			recommendActivityStatistics.setOneRecommendNum(0);
			recommendActivityStatistics.setTwoRecommendNum(0);
			recommendActivityStatistics.setThirdRecommendNum(0);
			recommendActivityStatistics.setUserId(userId);
			recommendActivityStatistics.setOneGiveBackAmount(BigDecimal.ZERO);
			recommendActivityStatistics.setTwoGiveBackAmount(BigDecimal.ZERO);
			recommendActivityStatistics.setThirdGiveBackAmount(BigDecimal.ZERO);
			recommendActivityStatistics.setGiveBackTotal(BigDecimal.ZERO);
			recommendActivityStatistics.setCreateTime(date);
		}
		if (RecommendActivityConstants.ONE == level) {
			recommendActivityStatistics.setOneRecommendNum(amount + recommendActivityStatistics.getOneRecommendNum());
		} else if (RecommendActivityConstants.TWO == level) {
			recommendActivityStatistics.setTwoRecommendNum(amount + recommendActivityStatistics.getTwoRecommendNum());
		} else if (RecommendActivityConstants.THIRD == level) {
			recommendActivityStatistics.setThirdRecommendNum(amount + recommendActivityStatistics.getThirdRecommendNum());
		}
		recommendActivityStatistics.setUpdateTime(DateUtils.now());
		saveOrUpdate(recommendActivityStatistics);
    }

    /**
     * 根据日期汇总
     *
     * @param userId
     * @param startTime
     * @param endTime
     * @return
     */
    public Object getRecommendActivityStatistics(Long userId, String startTime, String endTime) {
        return this.query().select(
                "IFNULL(sum(one_give_back_amount),0) AS oneGiveBackAmount",
                "IFNULL(sum(one_recommend_num),0) AS oneRecommendNum",
                "IFNULL(sum(two_give_back_amount),0) AS twoGiveBackAmount",
                "IFNULL(sum(two_recommend_num),0) AS twoRecommendNum",
                "IFNULL(sum(third_give_back_amount),0) AS thirdGiveBackAmount",
                "IFNULL(sum(third_recommend_num),0) AS thirdRecommendNum",
                "IFNULL(sum(third_recommend_num),0) AS thirdRecommendNum",
                "IFNULL(sum(give_back_total),0) AS giveBackTotal"
                ).eq("user_id", userId)
                .apply("DATE_FORMAT(create_time,'%Y-%m-%d') BETWEEN {0} AND {1}", startTime, endTime)
                .one();
    }

    /**
     * 统计汇总
     *
     * @param userId
     * @return
     */
    public Object getRecommendActivityStatisticsTotal(Long userId) {
        return this.query().select(
                "IFNULL(sum(one_give_back_amount),0) AS oneGiveBackAmount",
                "IFNULL(sum(one_recommend_num),0) AS oneRecommendNum",
                "IFNULL(sum(two_give_back_amount),0) AS twoGiveBackAmount",
                "IFNULL(sum(two_recommend_num),0) AS twoRecommendNum",
                "IFNULL(sum(third_give_back_amount),0) AS thirdGiveBackAmount",
                "IFNULL(sum(third_recommend_num),0) AS thirdRecommendNum",
                "IFNULL(sum(third_recommend_num),0) AS thirdRecommendNum",
                "IFNULL(sum(give_back_total),0) AS giveBackTotal"
                ).eq("user_id", userId).one();
    }

    /**
     * 推荐活动统计
     *
     * @param recommendActivitySearchDTO
     * @return
     */
    @Override
    public Result recommendActivityStatistics(RecommendActivitySearchDTO recommendActivitySearchDTO) {
        DateTime now = DateTime.now();
        Long userId = recommendActivitySearchDTO.getUserId();
        Integer searchType = recommendActivitySearchDTO.getSearchType();
        String startTime = recommendActivitySearchDTO.getStartTime();
        String endTime = recommendActivitySearchDTO.getEndTime();
        if (RecommendActivityConstants.ALL == recommendActivitySearchDTO.getSearchType()) {
            return Result.createSuccessData(getRecommendActivityStatisticsTotal(userId));
        }
        switch (searchType) {
            // 今日
            case RecommendActivityConstants.TODAY:
                startTime = now.toString(DateUtils.DATE_PATTERN);
                endTime = now.toString(DateUtils.DATE_PATTERN);
                break;
            // 昨日
            case RecommendActivityConstants.YESTERDAY:
                startTime = now.plusDays(-1).toString(DateUtils.DATE_PATTERN);
                endTime = now.plusDays(-1).toString(DateUtils.DATE_PATTERN);
                break;
            // 前三日
            case RecommendActivityConstants.THIRD_DAY:
                startTime = now.plusDays(-3).toString(DateUtils.DATE_PATTERN);
                endTime = now.plusDays(-1).toString(DateUtils.DATE_PATTERN);
                break;
            // 上周
            case RecommendActivityConstants.LASTWEEK:
                startTime = now.plusDays(-7).toString(DateUtils.DATE_PATTERN);
                endTime = now.plusDays(-1).toString(DateUtils.DATE_PATTERN);
                break;
            // 本月
            case RecommendActivityConstants.MONTH:
                startTime = DateUtils.getFirstDayOfThisMonth();
                endTime = DateUtils.getMaxDayOfThisMonth();
                break;
            // 上个月
            case RecommendActivityConstants.LASTMONTH:
                int currentYear = DateUtils.getCurrentYear();
                int currentMonth = DateUtils.getCurrentMonth();
                int month = currentMonth - 1;
                startTime = DateUtils.getFirstDayOfMonth(currentYear, month);
                endTime = DateUtils.getLastDayOfMonth(currentYear, month);
                break;
        }
        return Result.createSuccessData(getRecommendActivityStatistics(userId, startTime, endTime));
    }

	/**
	 * 處理推薦人數
	 *
	 * @author Tyd
	 * @date 2020-10-21 19:59
	 */
	@Override
	public void handlingRecommendNum(Long recommendUserId, Long createTime) {
		int count = 1;
		int level = 3;
		ImUser recommendUser = null;
		while (count <= level && (Objects.nonNull(recommendUserId) && recommendUserId > 0)) {
			recommendUser = PGTalkUserCache.getImUser(recommendUserId);
			if (Func.isEmpty(recommendUser) || Func.isEmpty(recommendUser.getId())) {
				return;
			}
			processingRecommendedActivityStatistics(recommendUserId, count, 1, new Date(createTime));
			recommendUserId = recommendUser.getRecommandUserId();
			count++;
		}
	}
}
