package org.springblade.im.finance.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_FINANCE_NAME
)
public interface IRedPacketClient {

	String API_PREFIX = "/client";
	String CHECK_AND_RETURN_RED = API_PREFIX + "/checkAndReturnRed";
	String NEW_YEAR_RED_ENVELOPES_CLEAR = API_PREFIX + "/new-year-red-envelopes-clear";

	@GetMapping(CHECK_AND_RETURN_RED)
	R checkAndReturnRed(@RequestParam Integer redPacketTimeOut);

	@GetMapping(NEW_YEAR_RED_ENVELOPES_CLEAR)
    R newYearRedEnvelopesClear();
}
