package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.im.activity.entity.RegisterActivityRecord;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.mapper.RegisterActivityRecordMapper;
import org.springblade.activity.service.RegisterActivityRecordService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * <p>
 * 注册活动记录 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-03
 */
@Service
public class RegisterActivityRecordServiceImpl extends ServiceImpl<RegisterActivityRecordMapper, RegisterActivityRecord> implements RegisterActivityRecordService {


    @Override
    public void saveRegisterActivityRecord(Long activityId, Long userId, Long recommendId, BigDecimal amount, String associateId,Integer activityType,Integer giftType) {
        RegisterActivityRecord registerActivityRecord = new RegisterActivityRecord();
        registerActivityRecord.setActivityId(activityId);
        registerActivityRecord.setUserId(userId);
        registerActivityRecord.setRecommendId(recommendId);
        registerActivityRecord.setAmount(amount);
        registerActivityRecord.setGiftType(giftType);
        registerActivityRecord.setAssociateId(associateId);
        registerActivityRecord.setActivityType(activityType);
		registerActivityRecord.setCreateTime(DateUtils.now());
		registerActivityRecord.setUpdateTime(DateUtils.now());
        this.save(registerActivityRecord);
    }

    @Override
    public boolean hasRecommend(Long recommendId, Long userId, Long activityId) {
        Integer count = baseMapper.selectCountRecommend(userId, recommendId, activityId);
        return count != null && count > 0;
    }

    @Override
    public BigDecimal getTotalBackAmount(Long activityId, Long recommendId) {
        BigDecimal amount = baseMapper.selectTotalBackAmount(activityId, recommendId);
        if (amount == null) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(amount.toString());
    }

}
