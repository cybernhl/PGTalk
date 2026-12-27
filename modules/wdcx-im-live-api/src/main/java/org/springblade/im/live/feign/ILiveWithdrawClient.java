package org.springblade.im.live.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_ADMIN_NAME
)
public interface ILiveWithdrawClient {

	String API_PREFIX = "/client";
	String automaticLiveSettlement = API_PREFIX + "/automaticLiveSettlement";
	String automaticVoiceChatSettlement = API_PREFIX + "/automaticVoiceChatSettlement";
	String automaticAgentLiveSettlement = API_PREFIX + "/automaticAgentLiveSettlement";

	@GetMapping(value = automaticLiveSettlement)
	R automaticLiveSettlement(@RequestParam String date);

	@GetMapping(value = automaticVoiceChatSettlement)
	R automaticVoiceChatSettlement(@RequestParam String date);

	@GetMapping(value = automaticAgentLiveSettlement)
	R automaticAgentLiveSettlement(@RequestParam Integer withdrawType, @RequestParam Integer checkoutPeriod, @RequestParam String date);
}
