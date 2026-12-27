package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.activity.entity.RecommendActivityRecord;

import java.math.BigDecimal;

/**
 * <p>
 * 推荐活动記錄 服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-01
 */
public interface RecommendActivityRecordService extends IService<RecommendActivityRecord> {

    /**
     * 推荐奖金记录
     *
     * @param activityId
     * @param userId
     * @param recommendUserId
     * @return
     */
    RecommendActivityRecord getRecommendActivityRecord(Long activityId, Long userId, Long recommendUserId);

    /**
     * 奖金汇总
     * @param userId
     * @return
     */
    Result getRecommendActivityCollect(Long userId);

    /**
     * 保存推荐奖金记录
     * @param activityId
     * @param title
     * @param userId
     * @param recommendUserId
     * @param level
     * @param giveBackAmount
     * @param rechargeAmount
     * @param associateId
     */

    void saveRecommendActivityRecord(Long activityId, String title, Long userId, Long recommendUserId, Integer level, BigDecimal giveBackAmount, BigDecimal rechargeAmount, BigDecimal giveBackLimit, String associateId);
}
