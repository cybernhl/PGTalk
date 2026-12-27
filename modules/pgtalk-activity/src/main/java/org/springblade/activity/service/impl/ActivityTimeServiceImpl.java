package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.activity.service.ActivityTimeService;
import org.springblade.im.activity.entity.ActivityTime;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.mapper.ActivityTimeMapper;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 活动时间 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Service
public class ActivityTimeServiceImpl extends ServiceImpl<ActivityTimeMapper, ActivityTime> implements ActivityTimeService {

	private List<ActivityTime> getActivityTimeList(Long activityId) {
		return this.lambdaQuery().eq(ActivityTime::getActivityId, activityId).list();
	}

    @Override
    public ActivityTime checkActivityTime(Long activityId) {
        List<ActivityTime> activityTimeList = getActivityTimeList(activityId);
        Date now = DateUtils.now();
		return activityTimeList.stream()
			.filter(item -> DateUtils.isInTime(item.getStartTime() + "-" + item.getEndTime(), now))
			.findFirst()
			.orElse(null);
	}
}
