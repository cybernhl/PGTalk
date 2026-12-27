package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.activity.entity.ActivityBuyCountRecord;
import org.springblade.im.mapper.ActivityBuyCountRecordMapper;
import org.springblade.activity.service.ActivityBuyCountRecordService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 活动购买次数记录 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-28
 */
@Service
public class ActivityBuyCountRecordServiceImpl extends ServiceImpl<ActivityBuyCountRecordMapper, ActivityBuyCountRecord> implements ActivityBuyCountRecordService {

    /**
     * 保存用户抽奖记录
     *
     * @author Tyd
     * @date 2020/4/21 20:05
     */
    @Override
    public void saveActivityBuyCountRecord(Long userId, Long activityId, String transactionId, BigDecimal price, String relationId, Integer amount) {
        ActivityBuyCountRecord imActivityBuyCountRecord = new ActivityBuyCountRecord();
        imActivityBuyCountRecord.setActivityId(activityId);
        imActivityBuyCountRecord.setUserId(userId);
        imActivityBuyCountRecord.setPrice(price);
        imActivityBuyCountRecord.setRelationId(relationId);
        imActivityBuyCountRecord.setAmount(amount);
        imActivityBuyCountRecord.setTransactionId(transactionId);
        imActivityBuyCountRecord.setCreateTime(DateUtil.now());
        imActivityBuyCountRecord.setUpdateTime(DateUtil.now());
        baseMapper.insert(imActivityBuyCountRecord);
    }

    @Override
    public Long getActivityBuyCountRecordCount(Date startTime, Date endTime, Long activityId, Long userId) {
        return baseMapper.selectActivityBuyCountRecordCount(startTime, endTime, activityId, userId);
    }
}
