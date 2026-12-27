package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.activity.entity.ActivityRecord;

/**
 * <p>
 * 活动抽奖记录 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface ActivityRecordService extends IService<ActivityRecord> {

    Long saveActivityRecord(Long userId, Long activityId, Integer prize, Double amount);
}
