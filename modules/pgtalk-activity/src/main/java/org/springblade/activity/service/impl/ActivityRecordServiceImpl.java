package org.springblade.activity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.core.tool.utils.DateUtil;
import org.springblade.im.activity.entity.ActivityRecord;
import org.springblade.im.mapper.ActivityRecordMapper;
import org.springblade.activity.service.ActivityRecordService;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 活动抽奖记录 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-11-30
 */
@Service
public class ActivityRecordServiceImpl extends ServiceImpl<ActivityRecordMapper, ActivityRecord> implements ActivityRecordService {
    /**
     * 保存用户抽奖记录
     *
     * @author Tyd
     * @date 2020/4/21 20:05
	 * @return
     */
    @Override
    public Long saveActivityRecord(Long userId, Long activityId, Integer prize, Double amount) {
        ActivityRecord imActivityRecord = new ActivityRecord();
        imActivityRecord.setActivityId(activityId);
        imActivityRecord.setUserId(userId);
        imActivityRecord.setDrawResult(prize);
        imActivityRecord.setAmount(amount);
        imActivityRecord.setCreateTime(DateUtil.now());
        imActivityRecord.setUpdateTime(DateUtil.now());
        this.save(imActivityRecord);
		return imActivityRecord.getId();
    }
}
