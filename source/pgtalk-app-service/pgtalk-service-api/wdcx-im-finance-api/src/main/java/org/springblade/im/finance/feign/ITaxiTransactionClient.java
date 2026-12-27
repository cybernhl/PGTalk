package org.springblade.im.finance.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.finance.dto.TaxiTransactionRecordDTO;
import org.springblade.im.finance.entity.TaxiTransactionRecord;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_FINANCE_NAME
)
public interface ITaxiTransactionClient {

	String API_PREFIX = "/client";
	String GET_TAXI_TRANSACTION_RECORD = API_PREFIX + "/get-taxi-transaction-record";
	String GET_TAXI_TRANSACTION_RECORD_BY_ORDER_ID = API_PREFIX + "/get-taxi-transaction-record-by-order-id";
	String CREDIT_CARD_PAY_SUCCESS = API_PREFIX + "/credit-card-pay-success";

	@PostMapping(GET_TAXI_TRANSACTION_RECORD)
	R<TaxiTransactionRecord> getTaxiTransactionRecord(@RequestParam Long userId, @RequestParam String transactionId);

	@PostMapping(GET_TAXI_TRANSACTION_RECORD_BY_ORDER_ID)
	R<TaxiTransactionRecord> getTaxiTransactionRecordByOrderId(@RequestParam String orderId);

	@PostMapping(CREDIT_CARD_PAY_SUCCESS)
	R<Map<String, Object>> creditCardPaySuccess(@RequestBody TaxiTransactionRecordDTO taxiTransactionRecord);
}
