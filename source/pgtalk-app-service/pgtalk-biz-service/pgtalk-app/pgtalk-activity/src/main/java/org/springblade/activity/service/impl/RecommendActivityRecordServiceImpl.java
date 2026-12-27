package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springblade.common.utils.Result;
import org.springblade.im.activity.entity.RecommendActivityRecord;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.common.tool.utils.MoneyFormatUtils;
import org.springblade.im.mapper.RecommendActivityRecordMapper;
import org.springblade.activity.service.RecommendActivityRecordService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * <p>
 * 推荐活动記錄 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-01
 */
@Service
public class RecommendActivityRecordServiceImpl extends ServiceImpl<RecommendActivityRecordMapper, RecommendActivityRecord> implements RecommendActivityRecordService {

    @Override
    public RecommendActivityRecord getRecommendActivityRecord(Long activityId, Long userId, Long recommendUserId) {
        return this.lambdaQuery().eq(RecommendActivityRecord::getUserId, userId).eq(RecommendActivityRecord::getRecommendUserId, recommendUserId).eq(RecommendActivityRecord::getActivityId, activityId).one();
    }

    /**
     * 根据日期汇总
     *
     * @param userId
     * @param startTime
     * @param endTime
     * @return
     */
    public BigDecimal getRecommendActivityStatistics(Long userId, String startTime, String endTime) {
        Map<String, Object> map = this.getMap(Wrappers.<RecommendActivityRecord>query().select("IFNULL(sum(give_back_amount),0) AS total ")
                .lambda().eq(RecommendActivityRecord::getUserId, userId)
                .apply("DATE_FORMAT(create_time,'%Y-%m-%d') BETWEEN {0} AND {1}", startTime, endTime)
        );
        String total = map.get("total").toString();
        if (StringUtils.isBlank(total)) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(total);
    }

    /**
     * 保存推荐活动记录
     *
     * @param activityId
     * @param title
     * @param userId
     * @param recommendUserId
     * @param level
     * @param giveBackAmount
     * @param associateId
     */
    @Override
    public void saveRecommendActivityRecord(Long activityId, String title, Long userId, Long recommendUserId, Integer level, BigDecimal giveBackAmount, BigDecimal rechargeAmount, BigDecimal giveBackLimit, String associateId) {
        RecommendActivityRecord recommendActivityRecord = new RecommendActivityRecord();
        recommendActivityRecord.setActivityId(activityId);
        recommendActivityRecord.setTitle(title);
        recommendActivityRecord.setUserId(userId);
        recommendActivityRecord.setRecommendUserId(recommendUserId);
        recommendActivityRecord.setLevel(level);
        recommendActivityRecord.setGiveBackAmount(giveBackAmount);
        recommendActivityRecord.setRechargeAmount(rechargeAmount);
        recommendActivityRecord.setGiveBackAmount(giveBackAmount);
        recommendActivityRecord.setAssociateId(associateId);
        recommendActivityRecord.setCreateTime(DateUtils.now());
        recommendActivityRecord.setUpdateTime(DateUtils.now());
        this.save(recommendActivityRecord);
    }

    /**
     * 奖金汇总
     * @param userId
     * @return
     */
    @Override
    public Result getRecommendActivityCollect(Long userId) {
        String startTime = DateTime.now().toString(DateUtils.DATE_PATTERN);
        String endTime = DateTime.now().toString(DateUtils.DATE_PATTERN);
        BigDecimal today = getRecommendActivityStatistics(userId, startTime, endTime);
        startTime = DateUtils.getFirstDayOfThisMonth();
        endTime = DateUtils.getMaxDayOfThisMonth();
        BigDecimal month = getRecommendActivityStatistics(userId, startTime, endTime);
        Map<String, String> result = Maps.newHashMap();
        result.put("today", MoneyFormatUtils.toString(today));
        result.put("month", MoneyFormatUtils.toString(month));
        return Result.createSuccessData(result);
    }
}
