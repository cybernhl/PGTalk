package org.springblade.finance.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.im.finance.entity.ConsumerRefundRecord;
import org.springblade.im.finance.enums.RefundStatus;
import org.springblade.im.mapper.ConsumerRefundRecordMapper;
import org.springblade.finance.service.ConsumerRefundRecordService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 消费退款记录 服务实现类
 * </p>
 *
 * @author azx
 * @since 2021-03-19
 */
@Service
public class ConsumerRefundRecordServiceImpl extends ServiceImpl<ConsumerRefundRecordMapper, ConsumerRefundRecord> implements ConsumerRefundRecordService {

    @Override
    public Result<PgPage<Map<String,Object>>> getConsumerRefundRecordList(Long userId, Integer pageNo) {
        IPage<Map<String, Object>> mapPage = new Page<>(pageNo, 10);
        List<Map<String, Object>> list = baseMapper.getConsumerRefundRecordList(userId, mapPage);
        return Result.createSuccessData(PgPage.of(mapPage.setRecords(list)));
    }

    @Override
    public ConsumerRefundRecord getConsumerRefundRecord(Long orderNo) {
        return this.lambdaQuery().eq(ConsumerRefundRecord::getOrderNo, orderNo).eq(ConsumerRefundRecord::getRefundStatus, RefundStatus.PENDING.getCode()).one();
    }


    @Override
    public Long saveConsumerRefundRecord(Long userId, Long businessId, Long orderNo, String transactionId, BigDecimal refundMoney, BigDecimal orderMoney, BigDecimal merchantRefundMoney, Integer payType, Integer status, String refundDesc, String extendData) {
        ConsumerRefundRecord consumerRefundRecord = new ConsumerRefundRecord();
        consumerRefundRecord.setUserId(userId);
        consumerRefundRecord.setOrderNo(orderNo);
        consumerRefundRecord.setBusinessId(businessId);
        consumerRefundRecord.setTransactionId(transactionId);
        consumerRefundRecord.setRefundMoney(refundMoney);
        consumerRefundRecord.setOrderMoney(orderMoney);
        consumerRefundRecord.setMerchantRefundMoney(merchantRefundMoney);
        consumerRefundRecord.setPayType(payType);
        consumerRefundRecord.setRefundStatus(status);
        consumerRefundRecord.setRefundDesc(refundDesc);
        consumerRefundRecord.setExtendData(extendData);
        consumerRefundRecord.setCreateTime(LocalDateTime.now());
        consumerRefundRecord.setUpdateTime(LocalDateTime.now());
        this.save(consumerRefundRecord);
        return consumerRefundRecord.getId();
    }
}
