package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import io.seata.spring.annotation.GlobalTransactional;
import org.apache.commons.lang3.StringUtils;
import org.springblade.activity.service.RecommendActivityRecordService;
import org.springblade.activity.service.RecommendActivityService;
import org.springblade.activity.service.RecommendActivityStatisticsService;
import org.springblade.common.enums.IsEnable;
import org.springblade.core.log.exception.ServiceException;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.im.activity.entity.RecommendActivity;
import org.springblade.im.activity.entity.RecommendActivityRecord;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.enums.WalletAccountEnum;
import org.springblade.im.finance.feign.IFinanceClient;
import org.springblade.im.finance.feign.IRechargeClient;
import org.springblade.im.mapper.RecommendActivityMapper;
import org.springblade.im.user.cache.PGTalkUserCache;
import org.springblade.im.user.entity.ImUser;
import org.springblade.im.user.feign.IAppUserClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 推荐活动 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-01
 */
@Service
public class RecommendActivityServiceImpl extends ServiceImpl<RecommendActivityMapper, RecommendActivity> implements RecommendActivityService {

    @Autowired
    private RecommendActivityRecordService recommendActivityRecordService;

    @Autowired
    private RecommendActivityStatisticsService recommendActivityStatisticsService;

    @Autowired
    private IRechargeClient rechargeClient;

    @Autowired
    private IFinanceClient financeClient;

    /**
     * 推荐活动
     *
     * @author Tyd
     * @date 2020/4/22 9:41
     */
    @Override
    public List<RecommendActivity> getRecommendActivityList() {
        return this.lambdaQuery().le(RecommendActivity::getStartTime, DateUtils.now()).ge(RecommendActivity::getEndTime, DateUtils.now()).eq(RecommendActivity::getStatus, IsEnable.enabled.getCode()).orderByDesc(RecommendActivity::getCreateTime).list();
    }

    /**
     * 處理推薦活動
     * @param userId
     */
    @Override
    @GlobalTransactional
    public void handlingRecommendedActivities(Long userId) {
		ImUser user = PGTalkUserCache.getImUser(userId);

        List<RecommendActivity> activityList = getRecommendActivityList();

        for (RecommendActivity recommendActivity : activityList) {
            // 处理奖励
            handlingReward(recommendActivity, user);
        }

    }

    /**
     * 發放獎金
     *
     * @author Tyd
     * @date 2020-10-21 19:59
     */
    public void handlingReward(RecommendActivity recommendActivity, ImUser user) {

        int count = 1;

        int level = 3;

        Long recommendUserId = user.getRecommandUserId();

		ImUser recommendUser = null;

        BigDecimal giveBackLimit = null;

        BigDecimal rechargePgTotal = rechargeClient.sumRechargePgTotal(user.getId(), recommendActivity.getStartTime().getTime(), recommendActivity.getEndTime().getTime()).getData();

        // 返利限额
        BigDecimal limit = recommendActivity.getGiveBackLimit();

        if (rechargePgTotal.compareTo(recommendActivity.getRechargeLimit()) >= 0) {

            while (count <= level && (Objects.nonNull(recommendUserId) && recommendUserId > 0)) {

                // 没有推荐人跳过
                recommendUser = PGTalkUserCache.getImUser(recommendUserId);
                if (Func.isEmpty(recommendUser) || Func.isEmpty(recommendUser.getId())) {
                    return;
                }

                // 判断是否领取过
                RecommendActivityRecord recommendActivityRecord = recommendActivityRecordService.getRecommendActivityRecord(recommendUserId, user.getId(), recommendActivity.getId());
                if (Objects.nonNull(recommendActivityRecord)) {
                    recommendUserId = recommendUser.getRecommandUserId();
                    count++;
                    continue;
                }

                // 判断是否满足返利条件
                giveBackLimit = rechargeClient.sumRechargePgTotal(recommendUserId, null, null).getData();
                if (giveBackLimit.compareTo(limit) < 0) {
                    recommendUserId = recommendUser.getRecommandUserId();
                    count++;
                    continue;
                }

                // 返利金额
                BigDecimal giveBackAmount = selectGiveBackAmount(count, recommendActivity);
                if (Objects.isNull(giveBackAmount) || giveBackAmount.compareTo(BigDecimal.ZERO) <= 0) {
                    recommendUserId = recommendUser.getRecommandUserId();
                    count++;
                    continue;
                }

                String history = saveWalletHistory(recommendUserId, giveBackAmount, recommendActivity.getTitle());
                if (StringUtils.isBlank(history)) {
                    recommendUserId = recommendUser.getRecommandUserId();
                    count++;
                    continue;
                }

                recommendActivityRecordService.saveRecommendActivityRecord(recommendActivity.getId(), recommendActivity.getTitle(), recommendUserId, user.getId(), count, giveBackAmount, rechargePgTotal, limit, history);

                recommendActivityStatisticsService.processingRecommendedActivityStatistics(recommendUserId, count, giveBackAmount);

                recommendUserId = recommendUser.getRecommandUserId();
                count++;
            }
        }
        if (Objects.nonNull(user.getRecommandUserId()) && user.getRecommandUserId() > 0) {
			ImUser nextUser = PGTalkUserCache.getImUser(user.getRecommandUserId());
            if (Func.isNotEmpty(nextUser) && Func.isNotEmpty(nextUser.getId())) {
                handlingReward(recommendActivity, nextUser);
            }
        }
    }

    /**
     * 流水明細
     * @param userId
     * @param amount
     * @return
     */
    private String saveWalletHistory(Long userId, BigDecimal amount, String content) {
		R<Long> singleTransaction = financeClient.singleTransaction(userId, userId, amount, content, "", 1, WalletAccountEnum.PT账户.getCode(), MoneyTypeEnum.推荐赠送.getCode());
		if (!singleTransaction.isSuccess()) {
			throw new ServiceException(singleTransaction.getMsg());
		}
		return singleTransaction.getData().toString();
    }

    /**
     * 回饋
     * @param level
     * @param recommendActivity
     * @return
     */
    private BigDecimal selectGiveBackAmount(Integer level, RecommendActivity recommendActivity) {
        BigDecimal giveBackAmount = null;
        switch (level) {
            case 1:
                giveBackAmount = recommendActivity.getOneGiveBack();
                break;
            case 2:
                giveBackAmount = recommendActivity.getTwoGiveBack();
                break;
            case 3:
                giveBackAmount = recommendActivity.getThirdGiveBack();
                break;
        }
        return giveBackAmount;
    }
}
