package org.springblade.activity.service;


import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.activity.entity.ActivityBuyCountRecord;

import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 活动购买次数记录 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-28
 */
public interface ActivityBuyCountRecordService extends IService<ActivityBuyCountRecord> {

    void saveActivityBuyCountRecord(Long userId, Long activityId, String transactionId, BigDecimal price, String relationId, Integer amount);

    Long getActivityBuyCountRecordCount(Date startTime, Date endTime, Long activityId, Long userId);
}
