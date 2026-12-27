package org.springblade.finance.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.apache.ibatis.annotations.Param;
import org.springblade.common.model.PgPage;
import org.springblade.common.utils.Result;
import org.springblade.core.tool.api.R;
import org.springblade.finance.model.dto.ConsumptionRefundDTO;
import org.springblade.im.finance.entity.ConsumerTransferRecord;
import org.springblade.im.finance.vo.ConsumerTransferRecordVO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * <p>
 * 消费转账记录 服务类
 * </p>
 *
 * @author azx
 * @since 2020-12-29
 */
public interface ConsumerTransferRecordService extends IService<ConsumerTransferRecord> {

    Long getConsumerTransfer(Long userId, Long destId, LocalDateTime startTime, LocalDateTime endTime);

    Long saveConsumerTransferRecord(Long userId, Long destId, BigDecimal amount, BigDecimal discount, BigDecimal realMoney, String associateId, Integer payType);

    Result<PgPage<ConsumerTransferRecordVO>> getConsumerTransferRecordList(Long userId, Integer pageNo);

	Result consumptionRefund(Long businessId, ConsumptionRefundDTO dto);

	R<Long> qrCodeCreditCardPaySuccess(Long userId, Long destId, String extendData, String associateId);

	Integer getConsumerPresentation( Long userId,Long destId, LocalDateTime startTime, LocalDateTime endTime);
}
