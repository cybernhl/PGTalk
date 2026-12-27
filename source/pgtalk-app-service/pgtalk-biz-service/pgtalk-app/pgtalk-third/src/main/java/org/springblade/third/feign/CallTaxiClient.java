package org.springblade.third.feign;

import lombok.AllArgsConstructor;
import org.springblade.core.tool.api.R;
import org.springblade.im.third.feign.ICallTaxiClient;
import org.springblade.third.service.CallTaxiService;
import org.springframework.web.bind.annotation.RestController;
import springfox.documentation.annotations.ApiIgnore;

/**
 * 大車隊叫車服務
 *
 * @author Tyd
 * @date 2021/12/14 10:47
 */
@ApiIgnore()
@RestController
@AllArgsConstructor
public class CallTaxiClient implements ICallTaxiClient {

	private CallTaxiService callTaxiService;

	@Override
	public R updateDispatchQuery(Long userId) {
		return R.status(callTaxiService.updateDispatchQuery(userId));
	}
}
