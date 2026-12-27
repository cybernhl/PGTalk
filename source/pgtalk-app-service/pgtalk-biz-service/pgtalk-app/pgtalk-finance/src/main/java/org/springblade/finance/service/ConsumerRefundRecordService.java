package org.springblade.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.im.finance.entity.ConsumerRefundRecord;

import java.math.BigDecimal;
import java.util.Map;

/**
 * <p>
 * 消费退款记录 服务类
 * </p>
 *
 * @author azx
 * @since 2021-03-19
 */
public interface ConsumerRefundRecordService extends IService<ConsumerRefundRecord> {

    Result<PgPage<Map<String,Object>>> getConsumerRefundRecordList(Long userId, Integer pageNo);

    ConsumerRefundRecord getConsumerRefundRecord(Long orderNo);

    Long saveConsumerRefundRecord(Long userId, Long businessId, Long orderNo, String transactionId, BigDecimal refundMoney, BigDecimal orderMoney, BigDecimal merchantRefundMoney, Integer payType, Integer status, String refundDesc, String extendData);
}
