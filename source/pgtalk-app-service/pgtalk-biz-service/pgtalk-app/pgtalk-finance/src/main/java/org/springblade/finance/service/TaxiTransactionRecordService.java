package org.springblade.finance.service;


import com.baomidou.mybatisplus.extension.service.IService;
import org.springblade.common.utils.Result;
import org.springblade.im.finance.dto.PayAnalyzeDataDTO;
import org.springblade.im.finance.dto.PayOrderDTO;
import org.springblade.im.finance.dto.TaxiTransactionRecordDTO;
import org.springblade.im.finance.entity.TaxiTransactionRecord;
import org.springblade.im.user.entity.ImUser;

import java.util.Map;

/**
 * <p>
 * 的士交易记录 服务类
 * </p>
 *
 * @author azx
 * @since 2021-02-01
 */
public interface TaxiTransactionRecordService extends IService<TaxiTransactionRecord> {

	TaxiTransactionRecord getTaxiTransactionRecord(Long userId, String transactionId);

	Result analyzeData(ImUser user, PayAnalyzeDataDTO dto);

    Result payOrder(ImUser user, PayOrderDTO dto);

	Map<String, Object> taxiPaySuccess(Integer moneyType, Integer payType, boolean createInvoice, TaxiTransactionRecordDTO taxiTransactionRecord);

	void callback(Long userId, TaxiTransactionRecord taxiTransactionRecord);
}
