package org.springblade.activity.service;


import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.im.activity.entity.ActivityPrize;

import java.util.List;

/**
 * <p>
 * 活动奖品 服务类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
public interface ActivityPrizeService extends IService<ActivityPrize> {

    List<ActivityPrize> getPrizeList (Long activityId);

    Integer numberOfPrizesRemaining(Long activityId);

    boolean refreshReward(Long activityId);
}
