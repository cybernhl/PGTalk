package org.springblade.im.live.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_ADMIN_NAME
)
public interface ILiveMessageClient {

	String API_PREFIX = "/client";
	String PULL_LIVE_MESSAGE = API_PREFIX + "/pull-live-message";

	@GetMapping(PULL_LIVE_MESSAGE)
	R pullLiveMessage(@RequestParam Integer isFinish);
}
