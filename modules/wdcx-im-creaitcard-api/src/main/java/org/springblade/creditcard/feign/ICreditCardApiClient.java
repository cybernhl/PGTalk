package org.springblade.creditcard.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.creditcard.dto.SinopacActiveRequestStatusDTO;
import org.springblade.creditcard.entity.CreditCardConsumerDetailRecord;
import org.springblade.creditcard.entity.CreditCardConsumerRecord;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_CREDIT_CARD_NAME
)
public interface ICreditCardApiClient {

	String API_PREFIX = "/client";
	String SAVE_CREDIT_CARD_TRANSACTION = API_PREFIX + "/save-credit-card-transaction";
	String GET_CREDIT_CARD_CONSUMER_RECORD = API_PREFIX + "/get-credit-card-consumer-record";
	String SAVE_CREDIT_CARD_CONSUMER_DETAIL_RECORD = API_PREFIX + "/save-credit-card-consumer-detail-record";
	String SINOPAC_REFUND = API_PREFIX + "/sinopac-refund";
	String UPDATE_CREDIT_CARD_CONSUMER_RECORD_STATUS = API_PREFIX + "/update-credit-card-consumer-record-status";
	String SINOPAC_ACTIVE_REQUEST_STATUS = API_PREFIX + "/sinopac-active-request-status";

	@PostMapping(SAVE_CREDIT_CARD_TRANSACTION)
	R<String> saveOrUpdateCreditCardConsumerRecord(@RequestBody CreditCardConsumerRecord creditCardConsumerRecord);

	@PostMapping(UPDATE_CREDIT_CARD_CONSUMER_RECORD_STATUS)
	R updateCreditCardConsumerRecordStatus(@RequestParam Long userId, @RequestParam String orderNo, @RequestParam Integer orderType, @RequestParam Integer status, @RequestParam String remark);

	@PostMapping(GET_CREDIT_CARD_CONSUMER_RECORD)
	R<CreditCardConsumerRecord> getCreditCardConsumerRecord(@RequestParam String associateId, @RequestParam Integer orderType);

	@PostMapping(SAVE_CREDIT_CARD_CONSUMER_DETAIL_RECORD)
	R saveOrUpdateCreditCardConsumerDetailRecord(@RequestBody CreditCardConsumerDetailRecord creditCardConsumerDetailRecord);

	@PostMapping(SINOPAC_REFUND)
	R sinopacRefund(@RequestParam String associateId, @RequestParam Integer orderType);

	@PostMapping(SINOPAC_ACTIVE_REQUEST_STATUS)
	R sinopacActiveRequestStatus(@RequestBody SinopacActiveRequestStatusDTO dto);
}
