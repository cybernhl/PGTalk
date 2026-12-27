package org.springblade.finance.feign;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springblade.core.tool.api.R;
import org.springblade.core.tool.utils.Func;
import org.springblade.finance.service.TaxiTransactionRecordService;
import org.springblade.im.common.tool.consant.TipConstant;
import org.springblade.im.finance.dto.TaxiTransactionRecordDTO;
import org.springblade.im.finance.entity.TaxiTransactionRecord;
import org.springblade.im.finance.enums.MoneyTypeEnum;
import org.springblade.im.finance.feign.ITaxiTransactionClient;
import org.springblade.im.third.enums.PayType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.Map;

/**
 * 大车队
 *
 * @author Tyd
 * @date 2021/10/26 15:06
 */
@Slf4j
@ApiIgnore()
@RestController
@AllArgsConstructor
public class TaxiTransactionClient implements ITaxiTransactionClient {

	@Autowired
	private TaxiTransactionRecordService taxiTransactionRecordService;

	@Override
	public R<TaxiTransactionRecord> getTaxiTransactionRecord(Long userId, String transactionId) {
		TaxiTransactionRecord taxiTransactionRecord = taxiTransactionRecordService.getTaxiTransactionRecord(userId, transactionId);
		if (Func.isEmpty(taxiTransactionRecord)) {
			return R.fail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		return R.data(taxiTransactionRecord);
	}

	@Override
	public R<TaxiTransactionRecord> getTaxiTransactionRecordByOrderId(String orderId) {
		TaxiTransactionRecord taxiTransactionRecord = taxiTransactionRecordService.getById(orderId);
		if (Func.isEmpty(taxiTransactionRecord)) {
			return R.fail(TipConstant.ORDER_DOES_NOT_EXIST);
		}
		return R.data(taxiTransactionRecord);
	}

	@Override
	public R<Map<String, Object>> creditCardPaySuccess(TaxiTransactionRecordDTO taxiTransactionRecord) {
		return R.data(taxiTransactionRecordService.taxiPaySuccess(MoneyTypeEnum.信用卡支付收入.getCode(), PayType.信用卡.getCode(), true, taxiTransactionRecord));
	}
}
