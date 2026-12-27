package org.springblade.im.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.im.activity.feign.IHoldingCurrencyCashBackClient;
import org.springblade.im.service.IHoldingCurrencyCashBackRecordService;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * Wallet Feign
 *
 * @author Chill
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class HoldingCurrencyCashBackClient implements IHoldingCurrencyCashBackClient {

	private IHoldingCurrencyCashBackRecordService holdingCurrencyCashBackRecordService;

	@Override
	public R generateRebatesRecord() {
		return holdingCurrencyCashBackRecordService.generateHoldingCurrencyRebates();
	}

	@Override
	public R grantHoldingCurrencyRebates() {
		return holdingCurrencyCashBackRecordService.grantHoldingCurrencyRebates();
	}
}
