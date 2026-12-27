package org.springblade.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.activity.entity.ActivityTime;

/**
 * <p>
 * 活动时间 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface ActivityTimeService extends IService<ActivityTime> {

    ActivityTime checkActivityTime(Long activityId);
}
