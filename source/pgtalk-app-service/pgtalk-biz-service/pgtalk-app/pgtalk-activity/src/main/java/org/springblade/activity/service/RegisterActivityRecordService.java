package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.activity.entity.RegisterActivityRecord;

import java.math.BigDecimal;

/**
 * <p>
 * 注册活动记录 服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-03
 */
public interface RegisterActivityRecordService extends IService<RegisterActivityRecord> {

    /**
     * 保存注册赠送记录
     *
     * @param activityId
     * @param userId
     * @param recommendId
     * @param amount
     * @param associateId
     */
    void saveRegisterActivityRecord(Long activityId, Long userId, Long recommendId, BigDecimal amount, String associateId,Integer activityType,Integer giftType);

    boolean hasRecommend(Long recommendId, Long userId, Long activityId);

    BigDecimal getTotalBackAmount(Long activityId, Long recommendId);
}
