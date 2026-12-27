package org.springblade.operation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.im.finance.entity.ConsumerAppealRecord;
import org.springblade.common.utils.Result;

public interface ConsumerAppealRecordService extends IService<ConsumerAppealRecord> {


    /**
     * 获取申诉记录
     * @param userId
     * @param pageNo
     * @return
     */
    Result<PgPage<ConsumerAppealRecord>> getConsumerAppealRecord(long userId, int pageNo);

    /**
     * 提交反馈
     *
     * @author Tyd
     * @date 2020/4/10 10:45
     */
    Result saveConsumerAppeal(ConsumerAppealRecord consumerAppealRecord);
}
