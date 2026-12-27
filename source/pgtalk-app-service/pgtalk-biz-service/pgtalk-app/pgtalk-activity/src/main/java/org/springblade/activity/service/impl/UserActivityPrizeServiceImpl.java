package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.activity.entity.UserActivityPrize;
import org.springblade.im.mapper.UserActivityPrizeMapper;
import org.springblade.activity.service.UserActivityPrizeService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * <p>
 * 用户奖品记录 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Service
public class UserActivityPrizeServiceImpl extends ServiceImpl<UserActivityPrizeMapper, UserActivityPrize> implements UserActivityPrizeService {

    @Override
    public void saveUserActivityPrize(Long userId, Integer prize, Integer amount) {

        UserActivityPrize activityPrize = baseMapper.selectByUserIdAndPrize(userId,prize);

        if (Objects.isNull(activityPrize)) {
            activityPrize = new UserActivityPrize();
            activityPrize.setUserId(userId);
            activityPrize.setPrize(prize);
            activityPrize.setAmount(amount);
            activityPrize.setCreateTime(DateUtil.now());
            activityPrize.setUpdateTime(DateUtil.now());
            this.save(activityPrize);
        } else {
            activityPrize.setAmount(activityPrize.getAmount() + amount);
            activityPrize.setUpdateTime(DateUtil.now());
            this.updateById(activityPrize);
        }
    }

    @Override
    public List<UserActivityPrize> getUserPrizeByUserId(Long userId) {
        return baseMapper.selectListByUserId(userId);
    }
}
