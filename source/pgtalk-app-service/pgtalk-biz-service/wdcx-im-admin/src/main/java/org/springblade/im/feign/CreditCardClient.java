package org.springblade.im.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.im.finance.feign.ICreditCardClient;
import org.springblade.im.service.ICreditCardConsumerDetailRecordService;
import org.springblade.im.service.ICreditCardConsumerRecordService;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.Map;

/**
 * 信用卡
 *
 * @author Tyd
 * @date 2021/09/01 11:38
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class CreditCardClient implements ICreditCardClient {

	private ICreditCardConsumerDetailRecordService creditCardConsumerDetailRecordService;

	private ICreditCardConsumerRecordService creditCardConsumerRecordService;

	@Override
	public R automaticGenerateSettlement(String date, String creditCardType, Integer day) {
		return creditCardConsumerRecordService.automaticGenerateSettlement(date, creditCardType, day);
	}

	@Override
	public R processCreditCardRefund(String creditCardType) {
		return creditCardConsumerRecordService.processCreditCardRefund(creditCardType);
	}

	@Override
	public R settlement(Map<String, Object> creditCardConsumerRecord) {
		return creditCardConsumerDetailRecordService.settlement(creditCardConsumerRecord.get("date").toString(), creditCardConsumerRecord.get("creditCardType").toString());
	}

	@Override
	public R settlementRepair(Map<String, Object> creditCardConsumerRecord) {
		return creditCardConsumerDetailRecordService.settlementRepair(
			creditCardConsumerRecord.get("date").toString(), creditCardConsumerRecord.get("creditCardType").toString(),
			creditCardConsumerRecord.get("dateList").toString(), creditCardConsumerRecord.get("tradeTypes").toString());
	}
}
