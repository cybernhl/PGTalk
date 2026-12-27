package org.springblade.im.user.feign;

import org.springblade.common.constant.LauncherConstant;
import org.springblade.core.tool.api.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(
	value = LauncherConstant.APPLICATION_IM_USER_NAME
)
public interface IUserAlertClient {

	String API_PREFIX = "/client";
	String SEND_ALERT = API_PREFIX + "/sendAlert";

	@GetMapping(SEND_ALERT)
	R sendAlert();
}
