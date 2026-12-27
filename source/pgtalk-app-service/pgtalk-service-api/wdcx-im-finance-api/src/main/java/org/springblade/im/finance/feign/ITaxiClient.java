package org.springblade.im.finance.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springblade.im.finance.entity.TaxiTransactionRecord;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * 巴士
 *
 * @author Tyd
 * @date 2021-02-19 14:17
 */
@FeignClient(
	value = LauncherConstant.APPLICATION_IM_ADMIN_NAME
)
public interface ITaxiClient {

	String API_PREFIX = "/client";
	String CALLBACK = API_PREFIX + "/taxi-callback";
	String LIST = API_PREFIX + "/taxi-list";
	String SETTLEMENT = API_PREFIX + "/taxi-settlement";
	String CANCEL = API_PREFIX + "/taxi-order-cancel";

	@PostMapping(CALLBACK)
	R callback(@RequestBody TaxiTransactionRecord taxiTransactionRecord);

	@GetMapping(LIST)
	R<List<TaxiTransactionRecord>> getTaxiTransactionRecord(@RequestParam Integer callbackStatus);

	@PostMapping(SETTLEMENT)
	R settlement(@RequestBody Map<String, Object> taxiTransactionRecord);

	@GetMapping(CANCEL)
	R cancel(@RequestParam Integer hours);
}
