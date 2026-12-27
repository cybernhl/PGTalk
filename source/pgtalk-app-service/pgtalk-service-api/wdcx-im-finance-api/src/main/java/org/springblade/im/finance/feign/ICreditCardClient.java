package org.springblade.im.finance.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_ADMIN_NAME
)
public interface ICreditCardClient {

	String API_PREFIX = "/client";
	String SETTLEMENT = API_PREFIX + "/credit-card-settlement";
	String SETTLEMENT_REPAIR = API_PREFIX + "/credit-card-settlement-repair";
	String AUTOMATIC_GENERATE_SETTLEMENT = API_PREFIX + "/automatic-generate-settlement";
	String PROCESS_CREDIT_CARD_REFUND = API_PREFIX + "/process-credit-card-refund";

	@PostMapping(AUTOMATIC_GENERATE_SETTLEMENT)
	R automaticGenerateSettlement(@RequestParam String date, @RequestParam String creditCardType, @RequestParam Integer day);

	@PostMapping(PROCESS_CREDIT_CARD_REFUND)
	R processCreditCardRefund(@RequestParam String creditCardType);

	@PostMapping(SETTLEMENT)
	R settlement(@RequestBody Map<String, Object> creditCardConsumerRecord);

	@PostMapping(SETTLEMENT_REPAIR)
    R settlementRepair(@RequestBody Map<String, Object> creditCardConsumerRecord);
}
