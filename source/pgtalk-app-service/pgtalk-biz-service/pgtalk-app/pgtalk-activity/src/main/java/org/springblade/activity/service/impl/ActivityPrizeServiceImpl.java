package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.activity.entity.ActivityPrize;
import org.springblade.im.mapper.ActivityPrizeMapper;
import org.springblade.activity.service.ActivityPrizeService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 活动奖品 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Service
public class ActivityPrizeServiceImpl extends ServiceImpl<ActivityPrizeMapper, ActivityPrize> implements ActivityPrizeService {

    @Override
    public List<ActivityPrize> getPrizeList (Long activityId) {
        return baseMapper.selectPrizeList(activityId);
    }

    @Override
    public Integer numberOfPrizesRemaining(Long activityId) {
        LambdaQueryWrapper<ActivityPrize> queryWrapper = Wrappers.<ActivityPrize>query().select("IFNULL(sum(remain_num), 0) as total").lambda().eq(ActivityPrize::getActivityId, activityId);
        Map<String, Object> map = this.getMap(queryWrapper);
        return Integer.parseInt(map.get("total").toString());
    }

    @Override
    public boolean refreshReward(Long activityId) {
       return this.lambdaUpdate().setSql("remain_num = amount").eq(ActivityPrize::getActivityId, activityId).update();
    }
}
