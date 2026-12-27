package org.springblade.creditcard.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.creditcard.entity.CreditCardConsumerRecord;

import java.math.BigDecimal;

/**
 * <p>
 * 信用卡消费记录 服务类
 * </p>
 *
 * @author azx
 * @since 2021-02-22
 */
public interface CreditCardConsumerRecordService extends IService<CreditCardConsumerRecord> {

	CreditCardConsumerRecord getCreditCardConsumerRecord(String orderNo, String creditCardType, Integer payStatus);

	CreditCardConsumerRecord getCreditCardConsumerRecord(String associateId, Integer orderType);

	void saveCreditCardConsumerRecord(String transactionId, String associateId, Long userId, Long destId, String creditCardType, BigDecimal amount, Integer orderType, String remark, String extendData);

	Result sinopacRefund(String associateId, Integer orderType);
}
