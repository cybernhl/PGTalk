package org.springblade.operation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang.StringUtils;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.common.model.PgPage;
import org.springblade.im.common.tool.utils.DateUtils;
import org.springblade.im.finance.entity.ConsumerAppealRecord;
import org.springblade.im.mapper.ConsumerAppealRecordMapper;
import org.springblade.operation.service.ConsumerAppealRecordService;
import org.springblade.common.utils.Result;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * <p>
 * 消费申诉记录 服务实现类
 * </p>
 *
 * @author azx
 * @since 2020-12-02
 */
@Service
public class ConsumerAppealRecordServiceImpl extends ServiceImpl<ConsumerAppealRecordMapper, ConsumerAppealRecord> implements ConsumerAppealRecordService {

    @Override
    public Result<PgPage<ConsumerAppealRecord>> getConsumerAppealRecord(long userId, int pageNo) {
        IPage<ConsumerAppealRecord> page = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNo, 10);
        QueryWrapper<ConsumerAppealRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .select(ConsumerAppealRecord::getCreateTime, ConsumerAppealRecord::getAppealType, ConsumerAppealRecord::getStatus)
                .eq(ConsumerAppealRecord::getUserId, userId)
                .orderByDesc(ConsumerAppealRecord::getCreateTime);
        return Result.createSuccessData(PgPage.of(this.page(page, queryWrapper)));
    }

    @Override
    public Result saveConsumerAppeal(ConsumerAppealRecord consumerAppealRecord) {

        if (Objects.isNull(consumerAppealRecord.getContactType())) {
            return Result.createFail(TipConstant.CONTACT_TYPE_NO_EMPTY);
        }

        if (StringUtils.isBlank(consumerAppealRecord.getContactNumber())) {
            return Result.createFail(TipConstant.CONTACT_NUMBER_NO_EMPTY);
        }

        if (Objects.isNull(consumerAppealRecord.getAppealType())) {
            return Result.createFail(TipConstant.APPEAL_TYPE_NO_EMPTY);
        }

        if (StringUtils.isBlank(consumerAppealRecord.getDescription())) {
            return Result.createFail(TipConstant.QUESTION_DESC_EMPTY);
        }
        consumerAppealRecord.setStatus(0);
		consumerAppealRecord.setCreateTime(DateUtils.now());
		consumerAppealRecord.setUpdateTime(DateUtils.now());
		this.save(consumerAppealRecord);
        return Result.createSimpleSuccess(TipConstant.FEEDBACK_SUCCESS);
    }
}
