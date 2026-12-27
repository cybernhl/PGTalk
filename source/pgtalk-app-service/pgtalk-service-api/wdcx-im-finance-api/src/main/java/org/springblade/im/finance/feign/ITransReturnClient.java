package org.springblade.im.finance.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author Tyd
 * @date 2021/04/28 16:49
 */
@FeignClient(
	value = LauncherConstant.APPLICATION_IM_FINANCE_NAME
)
public interface ITransReturnClient {

	String API_PREFIX = "/client";
	String AA_TRANS_RETURN = API_PREFIX + "/aaTransReturn";
	String TRANS_RETURN = API_PREFIX + "/transReturn";
	String QR_CODE_CREDIT_CARD_PAY_SUCCESS = API_PREFIX + "/qr-code-credit-card-pay-success";
	String GET_CONSUMER_PRESENTATION = API_PREFIX + "/get-consumer-presentation";

	@GetMapping(AA_TRANS_RETURN)
	R  aaTransReturn();

	@GetMapping(TRANS_RETURN)
	R transReturn();

	@PostMapping(QR_CODE_CREDIT_CARD_PAY_SUCCESS)
	R<Long> qrCodeCreditCardPaySuccess(@RequestParam Long userId, @RequestParam Long destId, @RequestParam String extendData, @RequestParam String associateId);

	@PostMapping(GET_CONSUMER_PRESENTATION)
	Integer getConsumerPresentation(@RequestParam Long userId,@RequestParam Long destId,@RequestParam String startTime, @RequestParam String endTime);
}
