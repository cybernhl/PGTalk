package org.springblade.im.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.im.finance.entity.TaxiTransactionRecord;
import org.springblade.im.service.ITaxiTransactionRecordService;
import org.springblade.im.finance.feign.ITaxiClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

import java.util.Map;

/**
 * 巴士
 *
 * @author Tyd
 * @date 2021/02/19 11:26
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class TaxiClient implements ITaxiClient {

	@Autowired
	private ITaxiTransactionRecordService taxiTransactionRecordService;

	@Override
	public R callback(TaxiTransactionRecord taxiTransactionRecord) {
		return taxiTransactionRecordService.callback(taxiTransactionRecord);
	}

	@Override
	public R getTaxiTransactionRecord(Integer callbackStatus) {
		return R.data(taxiTransactionRecordService.getTaxiTransactionRecordByCallbackStatus(callbackStatus));
	}

	@Override
	public R settlement(Map<String, Object> taxiTransactionRecord) {
		return taxiTransactionRecordService.settlement(taxiTransactionRecord);
	}

	@Override
	public R cancel(Integer hours) {
		return taxiTransactionRecordService.cancelExpiredOrders(hours);
	}
}
